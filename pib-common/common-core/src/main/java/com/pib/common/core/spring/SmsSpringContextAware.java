package com.pib.common.core.spring;

import com.pib.common.core.exception.SmsSystemException;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring Context 工具类
 * @author sunpeishuo
 * @date 2025/8/8
 */
@Component
public class SmsSpringContextAware implements ApplicationContextAware {
	
	private static Logger log = LoggerFactory.getLogger(SmsSpringContextAware.class);

    @Getter
    private static ApplicationContext applicationContext;

    // 缓存已获取的 Bean 实例
    private static final Map<Object, Object> beanCache = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        if (SmsSpringContextAware.applicationContext == null) {
            synchronized (SmsSpringContextAware.class) {
                if (SmsSpringContextAware.applicationContext == null) {
                    SmsSpringContextAware.applicationContext = applicationContext;
                    registerApi(ApplicationContext.class, SmsSpringContextAware.applicationContext);
                    log.info("ApplicationContext initialized successfully.");
                }
            }
        }
    }

    public static <T> void registerApi(Class<T> classType, T classObj){
        log.info("register api {}", classType.getName());
        beanCache.put(classType, classObj);
    }

    public static <T> T getApi(Class<T> classType){
        T t = (T) beanCache.get(classType);
        return t == null ? getApplicationContext().getBean(classType) : t;
    }

    /**
     * 通过class获取Bean
     */
    public static <T> T getBean(Class<T> clazz){
        if (clazz == null) {
            throw new IllegalArgumentException("Class must not be null");
        }
        try {
            return getApplicationContext().getBean(clazz);
        } catch (Exception e) {
            log.error("Failed to get bean by class: {}", clazz.getName(), e);
            throw new SmsSystemException("Error getting bean by class", e);
        }
    }

    /**
     * 通过名称获取Bean
     */
    public static Object getBean(String name){
        validateBeanName(name);
        return getApplicationContext().getBean(name);
    }

    /**
     * 校验 Bean 名称是否合法
     */
    private static void validateBeanName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Bean name must not be null or empty");
        }
    }

	public static ApplicationContext getApplicationContext() {
		return applicationContext;
	}

}