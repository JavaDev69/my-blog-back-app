package ru.yandex.practicum.blog.service.impl;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.service.CommentFacade;
import ru.yandex.practicum.blog.service.CommentService;
import ru.yandex.practicum.blog.service.PostService;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 19:20
 * @project my-blog-back-app
 */
@SpringJUnitConfig(CommentFacadeImpl.class)
class CommentFacadeImplTest {

    private static final long POST_ID = 17L;
    private static final long COMMENT_ID = 42L;
    private static final CommentCreateDto CREATE_REQUEST = new CommentCreateDto("Комментарий", POST_ID);
    private static final CommentDto COMMENT = new CommentDto(COMMENT_ID, "Комментарий", POST_ID);

    @Autowired
    private CommentFacadeImpl commentFacade;

    @MockitoBean
    private PostService postService;

    @MockitoBean
    private CommentService commentService;

    @Test
    void findAllByPostId_returnsCommentsForExistingPost() {
        givenExistingPost();
        var comments = List.of(COMMENT);
        when(commentService.findAllByPostId(POST_ID)).thenReturn(comments);

        assertEquals(comments, commentFacade.findAllByPostId(POST_ID));
    }

    @Test
    void findById_returnsRequestedComment() {
        givenExistingPost();
        when(commentService.findById(POST_ID, COMMENT_ID)).thenReturn(COMMENT);

        assertEquals(COMMENT, commentFacade.findById(POST_ID, COMMENT_ID));
    }

    @Test
    void addComment_returnsCreatedComment() {
        givenExistingPost();
        when(commentService.addComment(POST_ID, CREATE_REQUEST)).thenReturn(COMMENT);

        assertEquals(COMMENT, commentFacade.addComment(POST_ID, CREATE_REQUEST));
    }

    @Test
    void editComment_returnsUpdatedComment() {
        givenExistingPost();
        var request = new CommentDto(COMMENT_ID, "Изменённый текст", POST_ID);
        when(commentService.editComment(POST_ID, COMMENT_ID, request)).thenReturn(request);

        assertEquals(request, commentFacade.editComment(POST_ID, COMMENT_ID, request));
        verify(commentService).editComment(POST_ID, COMMENT_ID, request);
    }

    @Test
    void deleteComment_checksPostAndCommentBeforeDeleting() {
        givenExistingPost();
        when(commentService.findById(POST_ID, COMMENT_ID)).thenReturn(COMMENT);

        commentFacade.deleteComment(POST_ID, COMMENT_ID);

        var order = inOrder(postService, commentService);
        order.verify(postService).findById(POST_ID);
        order.verify(commentService).findById(POST_ID, COMMENT_ID);
        order.verify(commentService).deleteComment(POST_ID, COMMENT_ID);
    }

    @Test
    void deleteComment_whenCommentMissing_throwsWithoutDeleting() {
        givenExistingPost();
        when(commentService.findById(POST_ID, COMMENT_ID))
                .thenThrow(new CommentNotFoundException(POST_ID, COMMENT_ID));

        assertThrows(CommentNotFoundException.class, () -> commentFacade.deleteComment(POST_ID, COMMENT_ID));

        verify(commentService, never()).deleteComment(POST_ID, COMMENT_ID);
    }

    @ParameterizedTest
    @MethodSource("commentOperations")
    void whenPostMissing_throwsBeforeCallingCommentService(Consumer<CommentFacade> operation) {
        when(postService.findById(POST_ID)).thenThrow(new PostNotFoundException(POST_ID));

        assertThrows(PostNotFoundException.class, () -> operation.accept(commentFacade));

        verify(postService).findById(POST_ID);
        verifyNoInteractions(commentService);
    }

    private static Stream<Named<Consumer<CommentFacade>>> commentOperations() {
        return Stream.of(
                Named.of("findAllByPostId", facade -> facade.findAllByPostId(POST_ID)),
                Named.of("findById", facade -> facade.findById(POST_ID, COMMENT_ID)),
                Named.of("addComment", facade -> facade.addComment(POST_ID, CREATE_REQUEST)),
                Named.of("editComment", facade -> facade.editComment(POST_ID, COMMENT_ID, COMMENT)),
                Named.of("deleteComment", facade -> facade.deleteComment(POST_ID, COMMENT_ID))
        );
    }

    private void givenExistingPost() {
        var post = new PostResponseDto(POST_ID, "Заголовок", "Текст", Set.of(), 0L, 1L);
        when(postService.findById(POST_ID)).thenReturn(post);
    }
}
