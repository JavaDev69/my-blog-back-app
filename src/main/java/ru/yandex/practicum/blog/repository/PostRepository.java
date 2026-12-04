package ru.yandex.practicum.blog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
    String SELECT_POST_WITH_FILTER = """
             FROM posts p
            WHERE tags @> CAST(:tags AS varchar[])
            AND LOWER(title) LIKE LOWER(CONCAT('%', :search,'%'))
            """;

    String SELECT_POST_COMMENT_COUNT = "(SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count";

    String PAGEABLE_SELECT_POST_WITH_FILTER = SELECT_POST_WITH_FILTER + " ORDER BY id LIMIT :limit OFFSET :offset";

    @Query("SELECT p.*, " + SELECT_POST_COMMENT_COUNT + PAGEABLE_SELECT_POST_WITH_FILTER)
    List<PostWithCommentsCount> findWithFilters(
            @Param("search") String search,
            @Param("tags") String[] tags,
            @Param("limit") int limit,
            @Param("offset") long offset);

    @Query("SELECT COUNT(*) " + SELECT_POST_WITH_FILTER)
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

    @Query("SELECT p.*, " + SELECT_POST_COMMENT_COUNT + " FROM posts p WHERE p.id = :postId")
    Optional<PostWithCommentsCount> findByIdShort(@Param("postId") Long postId);

    @Query("""
            UPDATE posts
            SET likes_count = likes_count + 1
            WHERE id = :postId
            RETURNING likes_count
            """)
    Optional<Long> incrementLikes(@Param("postId") Long postId);
}
