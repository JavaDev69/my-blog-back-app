package ru.yandex.practicum.blog.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.PropertySource;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 18:32
 * @project my-blog-back-app
 */
@Configuration
@PropertySource(value = "classpath:application.properties", encoding = "UTF-8")
@PropertySource(
        value = "file:${user.home}/Developer/yandex/my-blog-back-app/.env",
        encoding = "UTF-8",
        ignoreResourceNotFound = true)
@EnableAspectJAutoProxy
public class AppConfig {

}
