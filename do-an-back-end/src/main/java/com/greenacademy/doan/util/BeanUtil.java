package com.greenacademy.doan.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * A utility class to provide access to Spring-managed beans from non-Spring managed classes.
 * This is crucial for components like JPA Entity Listeners which are created by JPA, not Spring.
 */
@Component
public class BeanUtil implements ApplicationContextAware {

    private static ApplicationContext context;

    /**
     * This method is called by the Spring container during application startup.
     * It provides the application context, which we store in a static variable.
     * @param applicationContext The application context to be used by this utility.
     * @throws BeansException
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /**
     * A static method to retrieve a Spring-managed bean by its class type.
     * @param beanClass The class of the bean to retrieve.
     * @param <T> The generic type of the bean.
     * @return The Spring-managed bean instance.
     */
    public static <T> T getBean(Class<T> beanClass) {
        return context.getBean(beanClass);
    }
}