package ru.yandex.practicum.blog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.exception.ForbiddenOperationException;
import ru.yandex.practicum.blog.service.CommentService;

import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 11:03
 * @project my-blog-back-app
 */
@RequiredArgsConstructor
@RequestMapping("/api/posts/{postId}/comments")
@RestController
public class PostCommentController {
    private final CommentService commentService;

    @GetMapping
    public List<CommentDto> getComments(@PathVariable("postId") Long postId) {
        return commentService.findAllByPostId(postId);
    }

    @GetMapping(value = "/{commentId}")
    public CommentDto getCommentById(@PathVariable("postId") Long postId,
                                     @PathVariable("commentId") Long commentId) {
        return commentService.findById(postId, commentId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public CommentDto addCommentToPost(@PathVariable("postId") Long postId,
                                       @Valid @RequestBody CommentCreateDto createDto) {
        checkId(postId, createDto::postId);
        return commentService.addComment(postId, createDto);
    }

    @PutMapping(value = "/{commentId}")
    public CommentDto editComment(@PathVariable("postId") Long postId,
                                  @PathVariable("commentId") Long commentId,
                                  @Valid @RequestBody CommentDto editDto) {
        checkId(postId, editDto::postId);
        checkId(commentId, editDto::id);
        return commentService.editComment(postId, commentId, editDto);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "/{commentId}")
    public void deleteComment(@PathVariable("postId") Long postId,
                              @PathVariable("commentId") Long commentId) {
        commentService.deleteComment(postId, commentId);
    }

    private void checkId(Long postId, LongSupplier idFunc) {
        if (!Objects.equals(postId, idFunc.getAsLong())) {
            throw new ForbiddenOperationException("Операция запрещена, несоответствие данных(id)");
        }
    }
}
