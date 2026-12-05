package ru.yandex.practicum.blog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostCreateDto;
import ru.yandex.practicum.blog.dto.PostEditDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.service.PostService;

/**
 * @author Andrew Vilkov
 * @created 30.11.2026 - 15:28
 * @project my-blog-back-app
 */
@RequiredArgsConstructor
@RequestMapping("/api/posts")
@RestController
public class PostController {
    private final PostService postService;

    @GetMapping
    public PagePostDto findAll(
            @RequestParam(value = "search", defaultValue = "", required = false) String search,
            Pageable pageable) {
        return postService.findAll(search, pageable);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public PostResponseDto createPost(@Valid @RequestBody PostCreateDto createDto) {
        return postService.create(createDto);
    }

    @GetMapping("/{id}")
    public PostResponseDto findById(@PathVariable("id") Long id) {
        return postService.findById(id);
    }

    @PutMapping("/{id}")
    public PostResponseDto editById(@PathVariable("id") Long id, @Valid @RequestBody PostEditDto editDto) {
        return postService.edit(id, editDto);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable("id") Long id) {
        postService.delete(id);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{id}/likes")
    public Long addLike(@PathVariable("id") Long id) {
        return postService.addLikeToPostById(id);
    }
}
