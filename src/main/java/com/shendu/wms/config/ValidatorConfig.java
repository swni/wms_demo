package com.shendu.wms.config;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

@Configuration
public class ValidatorConfig {

    /**
     * 配置JSR-303标准的Validator实例（返回javax.validation.Validator类型）
     */
    @Bean
    @Primary
    public javax.validation.Validator jsr303Validator() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();

        // 配置消息源（支持国际化）
        validatorFactoryBean.setValidationMessageSource(messageSource());

        // 快速失败模式
        validatorFactoryBean.setProviderClass(HibernateValidator.class);
        validatorFactoryBean.getValidationPropertyMap().put(
                "hibernate.validator.fail_fast", "true"
        );

        validatorFactoryBean.afterPropertiesSet();
        return validatorFactoryBean.getValidator(); // 返回JSR-303的Validator
    }

    /**
     * 方法参数校验器，依赖JSR-303的Validator
     */
    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        // 此处注入的是JSR-303的Validator，类型匹配
        processor.setValidator(jsr303Validator());
        return processor;
    }

    /**
     * Spring的Validator适配器（如需使用Spring的Validator接口时用）
     * 用于兼容需要org.springframework.validation.Validator类型的场景
     */
    @Bean
    public org.springframework.validation.Validator springValidator() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        validatorFactoryBean.setValidationMessageSource(messageSource());
        validatorFactoryBean.setProviderClass(HibernateValidator.class);
        validatorFactoryBean.afterPropertiesSet();
        return validatorFactoryBean; // 直接返回LocalValidatorFactoryBean（它实现了Spring的Validator）
    }

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(-1);
        return messageSource;
    }
}
