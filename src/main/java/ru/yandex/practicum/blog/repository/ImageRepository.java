package ru.yandex.practicum.blog.repository;

import org.springframework.data.repository.CrudRepository;
import ru.yandex.practicum.blog.model.PostImage;

import java.util.List;
import java.util.Optional;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 19:22
 * @project my-blog-back-app
 */
public interface ImageRepository extends CrudRepository<PostImage, Long> {
    Optional<PostImage> getByPostId(Long postId);

    List<PostImage> id(Long id);
    
    void deleteByPostId(Long id);

}
