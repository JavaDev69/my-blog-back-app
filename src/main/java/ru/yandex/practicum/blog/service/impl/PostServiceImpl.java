package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostCreateDto;
import ru.yandex.practicum.blog.dto.PostEditDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.exception.PostUpdateException;
import ru.yandex.practicum.blog.mapper.PostMapper;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.model.PostWithCommentsCount;
import ru.yandex.practicum.blog.repository.PostRepository;
import ru.yandex.practicum.blog.service.PostService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:11
 * @project my-blog-back-app
 */
@Transactional(readOnly = true)
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostMapper postMapper;
    private final PostRepository repository;

    @Override
    public boolean existById(Long id) {
        return repository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PagePostDto findAll(String search, Pageable pageable) {
        PostSearchAttribute searchAttr = getSearchAttr(search);
        Page<PostWithCommentsCount> postPage =
                repository.findWithFilters(searchAttr.text, searchAttr.tags, pageable);

        return postMapper.toPageDto(postPage);
    }

    @Transactional
    @Override
    public PostResponseDto create(PostCreateDto createDto) {
        Post entity = postMapper.toEntity(createDto);
        Post saved = repository.save(entity);
        return postMapper.toDto(saved);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    @Override
    public Long addLikeToPostById(Long id) {
        Integer updatedRow = repository.incrementLikes(id);

        if (updatedRow != 1) {
            throw new PostNotFoundException(id);
        }

        return repository.getLikeCountByPostId(id);
    }

    @Override
    public PostResponseDto findById(Long id) {
        PostWithCommentsCount post = getPostWithCommentsCountById(id);

        return postMapper.toDto(post);
    }

    @Transactional
    @Override
    public PostResponseDto edit(Long id, PostEditDto editDto) {
        Post post = getPostById(id);
        postMapper.partialUpdate(post, editDto);
        Integer updatedRow = repository.updatePost(
                post.getId(), post.getTitle(), post.getText(), post.getTags().toArray(String[]::new));

        if (updatedRow != 1) {
            throw new PostUpdateException(id);
        }

        PostWithCommentsCount saved = getPostWithCommentsCountById(id);
        return postMapper.toDto(saved);
    }

    private Post getPostById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));
    }

    private PostWithCommentsCount getPostWithCommentsCountById(Long id) {
        return repository.findByIdWithCommentsCount(id)
                .orElseThrow(() -> new PostNotFoundException(id));
    }

    private PostSearchAttribute getSearchAttr(String search) {
        String[] split = search.split("\\s+");
        List<String> searchText = new ArrayList<>();
        List<String> searchTag = new ArrayList<>();

        for (String str : split) {
            if (!StringUtils.hasText(str)) {
                continue;
            }
            if (str.startsWith("#")) {
                searchTag.add(str.substring(1));
            } else {
                searchText.add(str);
            }
        }
        return new PostSearchAttribute(
                String.join(" ", searchText),
                searchTag
        );
    }

    private record PostSearchAttribute(
            String text,
            List<String> tags
    ) {
    }
}
