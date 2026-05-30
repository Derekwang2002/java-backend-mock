package minispring.context;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import minispring.annotation.Autowired;
import minispring.annotation.Component;
import minispring.aop.LoggingProxyFactory;

public final class ApplicationContext {
    private final Map<Class<?>, Object> beans = new LinkedHashMap<>();

    public ApplicationContext(String basePackage) {
        List<Class<?>> candidates = scan(basePackage);
        createBeans(candidates);
        injectDependencies();
        applyBeanPostProcessors();
        injectDependencies();
    }

    public <T> T getBean(Class<T> requiredType) {
        return requiredType.cast(findBean(requiredType));
    }

    public List<Object> getBeans() {
        return List.copyOf(beans.values());
    }

    private void createBeans(List<Class<?>> candidates) {
        for (Class<?> candidate : candidates) {
            if (!isComponent(candidate) || candidate.isInterface()
                    || Modifier.isAbstract(candidate.getModifiers())) {
                continue;
            }
            try {
                Object bean = candidate.getDeclaredConstructor().newInstance();
                beans.put(candidate, bean);
                System.out.println("[IoC] created " + candidate.getSimpleName());
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Cannot create bean: " + candidate.getName(), exception);
            }
        }
    }

    private void applyBeanPostProcessors() {
        for (Map.Entry<Class<?>, Object> entry : beans.entrySet()) {
            entry.setValue(LoggingProxyFactory.wrapIfNeeded(entry.getValue()));
        }
    }

    private void injectDependencies() {
        for (Map.Entry<Class<?>, Object> entry : beans.entrySet()) {
            Class<?> beanClass = entry.getKey();
            Object bean = entry.getValue();
            if (!beanClass.isInstance(bean)) {
                continue;
            }
            for (Field field : beanClass.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Autowired.class)) {
                    continue;
                }
                Object dependency = findBean(field.getType());
                try {
                    field.setAccessible(true);
                    field.set(bean, dependency);
                    System.out.println("[DI]  injected " + field.getType().getSimpleName()
                            + " into " + beanClass.getSimpleName());
                } catch (IllegalAccessException exception) {
                    throw new IllegalStateException("Cannot inject field: " + field, exception);
                }
            }
        }
    }

    private Object findBean(Class<?> requiredType) {
        List<Object> matches = beans.values().stream()
                .filter(requiredType::isInstance)
                .toList();
        if (matches.size() != 1) {
            throw new IllegalStateException(
                    "Expected one bean for " + requiredType.getName() + " but found " + matches.size());
        }
        return matches.get(0);
    }

    private boolean isComponent(Class<?> candidate) {
        if (candidate.isAnnotationPresent(Component.class)) {
            return true;
        }
        for (Annotation annotation : candidate.getAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(Component.class)) {
                return true;
            }
        }
        return false;
    }

    private List<Class<?>> scan(String basePackage) {
        String packagePath = basePackage.replace('.', '/');
        URL resource = Thread.currentThread().getContextClassLoader().getResource(packagePath);
        if (resource == null || !"file".equals(resource.getProtocol())) {
            throw new IllegalStateException("Package is not available on the classpath: " + basePackage);
        }
        File directory = new File(URLDecoder.decode(resource.getFile(), StandardCharsets.UTF_8));
        List<Class<?>> classes = new ArrayList<>();
        collectClasses(directory, basePackage, classes);
        return classes;
    }

    private void collectClasses(File directory, String packageName, List<Class<?>> classes) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                collectClasses(file, packageName + "." + file.getName(), classes);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + "."
                        + file.getName().substring(0, file.getName().length() - ".class".length());
                try {
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException exception) {
                    throw new IllegalStateException("Cannot load class: " + className, exception);
                }
            }
        }
    }
}
