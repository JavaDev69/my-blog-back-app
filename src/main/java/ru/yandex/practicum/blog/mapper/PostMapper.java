package ru.yandex.practicum.blog.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;
import org.springframework.util.StringUtils;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostCreateDto;
import ru.yandex.practicum.blog.dto.PostEditDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.model.Post;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 16:38
 * @project my-blog-back-app
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.WARN
)
public interface PostMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "text", source = "text")
    @Mapping(target = "tags", source = "tags")
    @Mapping(target = "likesCount", source = "likesCount")
    @Mapping(target = "commentsCount", expression = "java(post.getComments().size())")
    @BeanMapping(ignoreUnmappedSourceProperties = "comments")
    PostResponseDto toDto(Post post);

    @Named("shortPost")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "text", source = "text", qualifiedByName = "toShortText")
    @Mapping(target = "tags", source = "tags")
    @Mapping(target = "likesCount", source = "likesCount")
    @Mapping(target = "commentsCount", expression = "java(post.getComments().size())")
    @BeanMapping(ignoreUnmappedSourceProperties = "comments")
    PostResponseDto toShortDto(Post post);

    @IterableMapping(
            qualifiedByName = "shortPost",
            nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    List<PostResponseDto> toDto(List<Post> post);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", constant = "0L")
    @Mapping(target = "comments", expression = "java(java.util.Collections.emptySet())")
    Post toEntity(PostCreateDto dto);

    @Mapping(target = "hasNext", expression = "java(page.hasNext())")
    @Mapping(target = "hasPrev", expression = "java(page.hasPrevious())")
    @Mapping(target = "lastPage", source = "totalPages")
    @Mapping(target = "posts", source = "content", defaultExpression = "java(java.util.Collections.emptyList())")
    @BeanMapping(unmappedSourcePolicy = ReportingPolicy.IGNORE)
    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    PagePostDto toPageDto(Page<Post> page);

    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", source = "id", ignore = true)
    @Mapping(target = "likesCount", ignore = true)
    @Mapping(target = "comments", ignore = true)
    void partialUpdate(@MappingTarget Post post, PostEditDto dto);

    @Named("toShortText")
    default String toShortText(String text) {
        if (!StringUtils.hasText(text) || text.length() <= 128) {
            return text;
        }

        return text.substring(0, 128).concat("...");
    }
}
