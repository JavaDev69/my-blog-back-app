package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.service.CommentFacade;
import ru.yandex.practicum.blog.service.CommentService;
import ru.yandex.practicum.blog.service.PostService;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 14:56
 * @project my-blog-back-app
 */
@Service
@RequiredArgsConstructor
public class CommentFacadeImpl implements CommentFacade {
    private final CommentService commentService;
    private final PostService postService;

    @Override
    public List<CommentDto> findAllByPostId(Long postId) {
        checkExistPostById(postId);
        return commentService.findAllByPostId(postId);
    }

    @Override
    public CommentDto findById(Long postId, Long commentId) {
        checkExistPostById(postId);
        return commentService.findById(postId, commentId);
    }

    @Override
    public CommentDto addComment(Long postId, CommentCreateDto createDto) {
        checkExistPostById(postId);
        return commentService.addComment(postId, createDto);
    }

    @Override
    public CommentDto editComment(Long postId, Long commentId, CommentDto editDto) {
        checkExistPostById(postId);
        return commentService.editComment(postId, commentId, editDto);
    }

    @Override
    public void deleteComment(Long postId, Long commentId) {
        checkExistPostById(postId);
        commentService.deleteComment(postId, commentId);
    }

    private void checkExistPostById(Long postId) {
        boolean exist = postService.existById(postId);

        if (!exist) {
            throw new PostNotFoundException(postId);
        }

    }
}
