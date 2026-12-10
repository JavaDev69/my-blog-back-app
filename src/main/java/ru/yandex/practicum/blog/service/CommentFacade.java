package ru.yandex.practicum.blog.service;

import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 14:56
 * @project my-blog-back-app
 */
public interface CommentFacade {
    List<CommentDto> findAllByPostId(Long postId);

    CommentDto findById(Long postId, Long commentId);

    CommentDto addComment(Long postId, CommentCreateDto createDto);

    CommentDto editComment(Long postId, Long commentId, CommentDto editDto);

    void deleteComment(Long postId, Long commentId);
}
