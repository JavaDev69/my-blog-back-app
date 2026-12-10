package ru.yandex.practicum.blog.controller;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.springframework.context.annotation.Bean;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 20:58
 * @project my-blog-back-app
 */
class ValidationTestConfig {
    @Bean
    LocalValidatorFactoryBean validator() {
        var validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        return validator;
    }
}
