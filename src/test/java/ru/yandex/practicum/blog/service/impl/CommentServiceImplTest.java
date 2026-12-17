package ru.yandex.practicum.blog.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.mapper.CommentMapperImpl;
import ru.yandex.practicum.blog.model.Comment;
import ru.yandex.practicum.blog.repository.CommentRepository;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 19:40
 * @project my-blog-back-app
 */
@SpringBootTest(classes = {CommentServiceImpl.class, CommentMapperImpl.class})
class CommentServiceImplTest {

    private static final long POST_ID = 17L;
    private static final long COMMENT_ID = 42L;

    @Autowired
    private CommentServiceImpl commentService;

    @MockitoBean
    private CommentRepository commentRepository;

    @MockitoBean
    private PostRepository postRepository;

    @Test
    void findAllByPostId_mapsCommentsInRepositoryOrder() {
        var first = comment(COMMENT_ID, "Первый");
        var second = comment(21L, "Второй");

        when(postRepository.existsById(any())).thenReturn(true);
        when(commentRepository.findAllByPostId(POST_ID)).thenReturn(List.of(first, second));

        var actual = commentService.findAllByPostId(POST_ID);
        List<CommentDto> expected = List.of(
                new CommentDto(COMMENT_ID, "Первый", POST_ID),
                new CommentDto(21L, "Второй", POST_ID));
        assertEquals(expected, actual);
    }

    @Test
    void findAllByPostId_whenPostHasNoComments_returnsEmptyList() {
        when(postRepository.existsById(any())).thenReturn(true);
        when(commentRepository.findAllByPostId(POST_ID)).thenReturn(List.of());

        assertEquals(List.of(), commentService.findAllByPostId(POST_ID));
    }

    @Test
    void findById_returnsCommentForPost() {
        when(postRepository.existsById(any())).thenReturn(true);
        when(commentRepository.findByIdAndPostId(COMMENT_ID, POST_ID))
                .thenReturn(Optional.of(comment(COMMENT_ID, "Комментарий")));

        var actual = commentService.findById(POST_ID, COMMENT_ID);
        CommentDto expected = new CommentDto(COMMENT_ID, "Комментарий", POST_ID);
        assertEquals(expected, actual);
    }

    @Test
    void findById_whenCommentMissing_throws() {
        when(postRepository.existsById(any())).thenReturn(true);
        when(commentRepository.findByIdAndPostId(COMMENT_ID, POST_ID)).thenReturn(Optional.empty());

        var exception = assertThrows(CommentNotFoundException.class, () -> commentService.findById(POST_ID, COMMENT_ID));

        assertEquals("Комментарий с id '%d' к посту '%d' не найден.".formatted(COMMENT_ID, POST_ID),
                exception.getMessage());
    }

    @Test
    void addComment_savesDraftAndReturnsGeneratedId() {
        when(postRepository.existsById(any())).thenReturn(true);
        var request = new CommentCreateDto("Новый комментарий", POST_ID);
        var draft = comment(null, request.text());
        var saved = comment(COMMENT_ID, request.text());
        when(commentRepository.save(draft)).thenReturn(saved);

        var actual = commentService.addComment(POST_ID, request);

        assertEquals(new CommentDto(COMMENT_ID, request.text(), POST_ID), actual);
        verify(commentRepository).save(draft);
    }

    @Test
    void editComment_updatesStoredText() {
        when(postRepository.existsById(any())).thenReturn(true);
        var stored = comment(COMMENT_ID, "Старый текст");
        var request = new CommentDto(COMMENT_ID, "Новый текст", POST_ID);
        var updated = comment(COMMENT_ID, request.text());
        when(commentRepository.findByIdAndPostId(COMMENT_ID, POST_ID)).thenReturn(Optional.of(stored));
        when(commentRepository.save(updated)).thenReturn(updated);

        var actual = commentService.editComment(POST_ID, COMMENT_ID, request);

        assertEquals(request, actual);
        verify(commentRepository).save(updated);
    }

    @Test
    void editComment_whenCommentMissing_throwsWithoutSaving() {
        when(postRepository.existsById(any())).thenReturn(true);
        var request = new CommentDto(COMMENT_ID, "Новый текст", POST_ID);
        when(commentRepository.findByIdAndPostId(COMMENT_ID, POST_ID)).thenReturn(Optional.empty());

        assertThrows(CommentNotFoundException.class, () -> commentService.editComment(POST_ID, COMMENT_ID, request));

        verify(commentRepository, never()).save(any());
    }

    @Test
    void deleteComment_deletesByCommentAndPostIds() {
        when(postRepository.existsById(any())).thenReturn(true);
        when(commentRepository.deleteByIdAndPostId(COMMENT_ID, POST_ID)).thenReturn(1);

        commentService.deleteComment(POST_ID, COMMENT_ID);

        verify(commentRepository).deleteByIdAndPostId(COMMENT_ID, POST_ID);
    }

    private static Comment comment(Long id, String text) {
        var comment = new Comment();
        comment.setId(id);
        comment.setPostId(POST_ID);
        comment.setText(text);
        return comment;
    }
}
