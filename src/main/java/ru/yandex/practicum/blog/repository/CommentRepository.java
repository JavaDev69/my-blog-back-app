package ru.yandex.practicum.blog.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import ru.yandex.practicum.blog.model.Comment;

import java.util.List;
import java.util.Optional;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:12
 * @project my-blog-back-app
 */
public interface CommentRepository extends ListCrudRepository<Comment, Long>, ListPagingAndSortingRepository<Comment, Long> {
    List<Comment> findAllByPostId(Long postId);

    Optional<Comment> findByIdAndPostId(Long id, Long postId);

    void deleteByIdAndPostId(Long id, Long postId);
}
