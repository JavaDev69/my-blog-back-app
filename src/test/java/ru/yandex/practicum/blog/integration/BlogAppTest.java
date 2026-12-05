package ru.yandex.practicum.blog.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import ru.yandex.practicum.blog.WebConfiguration;
import ru.yandex.practicum.blog.config.AppConfig;
import ru.yandex.practicum.blog.config.JdbcConfig;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 17:29
 * @project my-blog-back-app
 */
@SpringJUnitConfig(classes = {
        AppConfig.class,
        JdbcConfig.class,
        WebConfiguration.class
})
@WebAppConfiguration
@TestPropertySource("classpath:application-test.properties")
public class BlogAppTest {

    @Test
    @DisplayName("Проверка поднятия контекста")
    void contextLoads() {

    }


}
