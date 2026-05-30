package minispring.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import minispring.annotation.Logged;

public final class LoggingProxyFactory {
    private LoggingProxyFactory() {
    }

    public static Object wrapIfNeeded(Object bean) {
        Class<?> beanClass = bean.getClass();
        Class<?>[] interfaces = beanClass.getInterfaces();
        if (interfaces.length == 0 || !hasLoggedMethod(beanClass)) {
            return bean;
        }

        return Proxy.newProxyInstance(
                beanClass.getClassLoader(),
                interfaces,
                (proxy, method, args) -> invokeWithLogging(bean, method, args));
    }

    private static boolean hasLoggedMethod(Class<?> beanClass) {
        for (Method method : beanClass.getMethods()) {
            if (method.isAnnotationPresent(Logged.class)) {
                return true;
            }
        }
        return false;
    }

    private static Object invokeWithLogging(Object target, Method interfaceMethod, Object[] args)
            throws Throwable {
        Method targetMethod = target.getClass()
                .getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
        boolean logged = targetMethod.isAnnotationPresent(Logged.class);
        if (logged) {
            System.out.println("[AOP] before " + target.getClass().getSimpleName()
                    + "." + targetMethod.getName());
        }
        try {
            Object result = targetMethod.invoke(target, args);
            if (logged) {
                System.out.println("[AOP] after  " + target.getClass().getSimpleName()
                        + "." + targetMethod.getName());
            }
            return result;
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }
}

