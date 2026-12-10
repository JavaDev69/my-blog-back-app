package ru.yandex.practicum.blog.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostCreateDto;
import ru.yandex.practicum.blog.dto.PostEditDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.mapper.PostMapperImpl;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.model.PostWithCommentsCount;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.yandex.practicum.blog.service.testdata.PostTestDataProvider.createValidPost;
import static ru.yandex.practicum.blog.service.testdata.PostTestDataProvider.createValidPostWithCommentsCount;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 15:40
 * @project my-blog-back-app
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {PostServiceImpl.class, PostMapperImpl.class})
class PostServiceImplTest {
    static final Long POST_ID = 2L;

    @MockitoBean
    private PostRepository postRepository;

    @Autowired
    private PostServiceImpl postService;

    @BeforeEach
    void setUp() {
        Mockito.reset(postRepository);
    }

    @ParameterizedTest
    @MethodSource("searchSuccess")
    void findAll_parsedTextTagsAndPageable_success(String search, String expectedText, List<String> expectedTags) {
        var pageable = PageRequest.of(0, 10);
        Page<PostWithCommentsCount> page = Page.empty(pageable);
        var expected = new PagePostDto(Collections.emptyList(), false, false, 0);

        when(postRepository.findWithFilters(any(), any(), any())).thenReturn(page);

        var actual = postService.findAll(search, pageable);

        assertEquals(expected, actual);
        verify(postRepository, times(1)).findWithFilters(expectedText, expectedTags, pageable);
    }

    public static Stream<Arguments> searchSuccess() {
        return Stream.of(
                Arguments.of("", "", Collections.emptyList()),
                Arguments.of(" \t", "", Collections.emptyList()),
                Arguments.of("   java    spring   ", "java spring", Collections.emptyList()),
                Arguments.of("   #java    #spring   ", "", List.of("java", "spring")),
                Arguments.of("   #java  test  #spring   text", "test text", List.of("java", "spring")),
                Arguments.of("#java #spring", "", List.of("java", "spring")),
                Arguments.of("#java#spring", "", List.of("java#spring"))
        );
    }

    @Test
    void create_success() {
        Set<String> tags = Collections.singleton("java");
        PostCreateDto request = new PostCreateDto("Title", "Text", tags);
        Post draft = Post.builder().title("Title").text("Text").likesCount(0L).tags(tags).build();
        Post saved = draft.toBuilder().id(1L).build();
        var expected = new PostResponseDto(1L, "Title", "Text", tags, 0L, 0L);

        when(postRepository.save(draft)).thenReturn(saved);

        var actual = postService.create(request);

        assertEquals(expected, actual);
    }

    @Test
    void delete_byId_success() {
        postService.delete(POST_ID);

        verify(postRepository, times(1)).deleteById(POST_ID);
    }

    @Test
    void addLikeToPostById_returnUpdatedLikesCount_success() {
        when(postRepository.incrementLikes(POST_ID)).thenReturn(Optional.of(6L));

        var actual = postService.addLikeToPostById(POST_ID);

        assertEquals(6L, actual);
    }

    @Test
    void addLikeToPostById_whenPostNotExist_throw() {
        when(postRepository.incrementLikes(POST_ID)).thenReturn(Optional.empty());

        PostNotFoundException exception = assertThrows(PostNotFoundException.class,
                () -> postService.addLikeToPostById(POST_ID));

        assertEquals("Пост с id '%d' не найден.".formatted(POST_ID), exception.getMessage());
    }

    @Test
    void findById_returnsPost_success() {
        PostWithCommentsCount post = createValidPostWithCommentsCount();
        var expected = new PostResponseDto(
                post.id(), post.title(), post.text(), post.tags(),
                post.likesCount(), post.commentsCount());

        when(postRepository.findByIdShort(post.id())).thenReturn(Optional.of(post));

        PostResponseDto actual = postService.findById(post.id());

        assertEquals(expected, actual);
    }

    @Test
    void findById_whenPostMissing_throw() {
        when(postRepository.findByIdShort(POST_ID)).thenReturn(Optional.empty());

        PostNotFoundException exception = assertThrows(PostNotFoundException.class,
                () -> postService.findById(POST_ID));

        assertEquals("Пост с id '%d' не найден.".formatted(POST_ID), exception.getMessage());
    }

    @Test
    void edit_success() {
        Post post = createValidPost();
        Post postEdited = post.toBuilder().title(post.getTitle() + " edit").build();
        Long id = post.getId();
        var request = new PostEditDto(id, postEdited.getTitle(), null, null);
        var updated = new PostWithCommentsCount(id, postEdited.getTitle(),
                postEdited.getText(), postEdited.getLikesCount(), 3L, postEdited.getTags());
        var expected = new PostResponseDto(id, postEdited.getTitle(), postEdited.getText(),
                postEdited.getTags(), postEdited.getLikesCount(), 3L);

        when(postRepository.findById(id)).thenReturn(Optional.of(post));
        when(postRepository.updatePost(eq(id), any(), any(), any())).thenReturn(1);
        when(postRepository.findByIdShort(id)).thenReturn(Optional.of(updated));

        PostResponseDto actual = postService.edit(id, request);

        assertEquals(expected, actual);
        verify(postRepository, times(1)).findById(id);
        verify(postRepository, times(1)).updatePost(eq(id), any(), any(), any());
        verify(postRepository, times(1)).findByIdShort(id);
    }

    @Test
    void edit_whenPostMissing_throw() {
        var request = new PostEditDto(POST_ID, "Новый заголовок", null, null);

        when(postRepository.findById(POST_ID)).thenReturn(Optional.empty());

        PostNotFoundException exception = assertThrows(PostNotFoundException.class,
                () -> postService.edit(POST_ID, request));

        assertEquals("Пост с id '%d' не найден.".formatted(POST_ID), exception.getMessage());
    }

}