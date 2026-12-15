package ru.yandex.practicum.blog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.model.PostWithCommentsCount;

import java.util.List;
import java.util.Optional;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:12
 * @project my-blog-back-app
 */
public interface PostRepository extends ListCrudRepository<Post, Long> {

    @Query("""
            SELECT p.*, (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count
            FROM posts p
            WHERE p.tags IS NOT NULL
            AND NOT EXISTS (
                SELECT 1
                FROM UNNEST(CAST(:tags AS VARCHAR ARRAY)) AS requested(tag)
                WHERE (requested.tag = ANY(p.tags)) IS NOT TRUE
                )
            AND LOWER(title) LIKE LOWER(CONCAT('%', :search,'%'))
            ORDER BY id DESC LIMIT :limit OFFSET :offset
            """)
    List<PostWithCommentsCount> findWithFilters(
            @Param("search") String search,
            @Param("tags") String[] tags,
            @Param("limit") int limit,
            @Param("offset") long offset);

    @Query("""
            SELECT COUNT(*)
            FROM posts p
            WHERE p.tags IS NOT NULL
            AND NOT EXISTS (
                SELECT 1
                FROM UNNEST(CAST(:tags AS VARCHAR ARRAY)) AS requested(tag)
                WHERE (requested.tag = ANY(p.tags)) IS NOT TRUE
                )
            AND LOWER(title) LIKE LOWER(CONCAT('%', :search,'%'))
            """)
    long countWithFilters(@Param("search") String search,
                          @Param("tags") String[] tags);

    default Page<PostWithCommentsCount> findWithFilters(String search, List<String> tags, Pageable pageable) {
        String[] tagsArray = tags.toArray(String[]::new);
        List<PostWithCommentsCount> posts =
                findWithFilters(search, tagsArray, pageable.getPageSize(), pageable.getOffset());

        long total = countWithFilters(search, tagsArray);

        return new PageImpl<>(posts, pageable, total);
    }

    @Query("""
            SELECT id
            FROM posts
            WHERE id = :postId
            FOR NO KEY UPDATE
            """)
    Optional<Long> lockIdForImageUpdate(@Param("postId") Long postId);

    @Query("""
            SELECT p.*, (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count
            FROM posts p
            WHERE p.id = :postId
            """)
    Optional<PostWithCommentsCount> findByIdShort(@Param("postId") Long postId);

    @Modifying
    @Query("""
            UPDATE posts
            SET likes_count = likes_count + 1
            WHERE id = :postId
            """)
    Optional<Long> incrementLikes(@Param("postId") Long postId);

    @Modifying
    @Query("""
            UPDATE posts
            SET title = :title, text = :text, tags = :tags
            WHERE id = :id
            """)
    Integer updatePost(
            @Param("id") Long id,
            @Param("title") String title,
            @Param("text") String text,
            @Param("tags") String[] tags);

    @Query("""
            SELECT p.likes_count
            FROM posts p
            WHERE id = :id
            """)
    Long getLikeCountByPostId(@Param("id") Long id);
}
