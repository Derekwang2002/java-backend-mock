package minispring.web;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import minispring.annotation.GetMapping;
import minispring.annotation.RestController;
import minispring.context.ApplicationContext;

public final class MiniDispatcher {
    private final Map<String, Handler> getHandlers = new LinkedHashMap<>();

    public MiniDispatcher(ApplicationContext context) {
        for (Object bean : context.getBeans()) {
            Class<?> beanClass = bean.getClass();
            if (!beanClass.isAnnotationPresent(RestController.class)) {
                continue;
            }
            for (Method method : beanClass.getDeclaredMethods()) {
                GetMapping mapping = method.getAnnotation(GetMapping.class);
                if (mapping != null) {
                    getHandlers.put(mapping.value(), new Handler(bean, method));
                    System.out.println("[MVC] mapped GET " + mapping.value()
                            + " -> " + beanClass.getSimpleName() + "." + method.getName());
                }
            }
        }
    }

    public Object handleGet(String path, Map<String, String> query) {
        Handler handler = getHandlers.get(path);
        if (handler == null) {
            throw new IllegalArgumentException("No GET handler for " + path);
        }
        try {
            Method method = handler.method();
            if (method.getParameterCount() == 0) {
                return method.invoke(handler.controller());
            }
            if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == Map.class) {
                return method.invoke(handler.controller(), query);
            }
            throw new IllegalStateException("Unsupported handler signature: " + method);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot invoke handler", exception);
        } catch (InvocationTargetException exception) {
            throw new IllegalStateException("Handler failed", exception.getCause());
        }
    }

    private record Handler(Object controller, Method method) {
    }
}

