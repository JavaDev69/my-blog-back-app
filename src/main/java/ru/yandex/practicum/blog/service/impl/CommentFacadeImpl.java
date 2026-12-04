package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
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
        PostResponseDto post = postService.findById(postId);
        return commentService.findAllByPostId(post.id());
    }

    @Override
    public CommentDto findById(Long postId, Long commentId) {
        PostResponseDto post = postService.findById(postId);
        return commentService.findById(post.id(), commentId);
    }

    @Override
    public CommentDto addComment(Long postId, CommentCreateDto createDto) {
        PostResponseDto post = postService.findById(postId);
        return commentService.addComment(post.id(), createDto);
    }

    @Override
    public CommentDto editComment(Long postId, Long commentId, CommentDto editDto) {
        PostResponseDto post = postService.findById(postId);
        return commentService.editComment(post.id(), commentId, editDto);
    }

    @Override
    public void deleteComment(Long postId, Long commentId) {
        PostResponseDto post = postService.findById(postId);
        CommentDto comment = commentService.findById(post.id(), commentId);
        commentService.deleteComment(post.id(), comment.id());
    }
}
