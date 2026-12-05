package ru.yandex.practicum.blog.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.blog.dto.CommentDto;

import java.util.Collections;
import java.util.List;

/**
 * Специальный маршрут маскирует дефект клиента
 *
 * @author Andrew Vilkov
 * @created 03.12.2026 - 14:12
 * @project my-blog-back-app
 */
@RequestMapping("/api/posts/undefined/comments")
@RestController
public class CommentUndefinedController {

    /**
     * Баг фронта(в JavaScript), из-за которой переменная post.id
     * оказалась равна {@code undefined} в момент формирования URL-запроса
     * и потом идет попытка получить список комментариев с этим значением
     *
     * @return пустой список
     */
    @GetMapping
    public List<CommentDto> undefined() {
        return Collections.emptyList();
    }
}
