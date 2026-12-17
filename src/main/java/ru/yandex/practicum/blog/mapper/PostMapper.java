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
import ru.yandex.practicum.blog.model.PostWithCommentsCount;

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
    int MAX_SHORT_TEXT_SIZE = 128;

    @Mapping(target = "commentsCount", constant = "0L")
    PostResponseDto toDto(Post post);

    PostResponseDto toDto(PostWithCommentsCount post);

    @Named("shortPost")
    @Mapping(target = "text", source = "text", qualifiedByName = "toShortText")
    PostResponseDto toShortDto(PostWithCommentsCount post);

    @IterableMapping(
            qualifiedByName = "shortPost",
            nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    List<PostResponseDto> toDto(List<PostWithCommentsCount> post);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", constant = "0L")
    @Mapping(target = "tags", source = "tags", defaultExpression = "java(java.util.Collections.emptySet())")
    Post toEntity(PostCreateDto dto);

    @Mapping(target = "hasNext", expression = "java(page.hasNext())")
    @Mapping(target = "hasPrev", expression = "java(page.hasPrevious())")
    @Mapping(target = "lastPage", source = "totalPages")
    @Mapping(target = "posts", source = "content", defaultExpression = "java(java.util.Collections.emptyList())")
    @BeanMapping(unmappedSourcePolicy = ReportingPolicy.IGNORE)
    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    PagePostDto toPageDto(Page<PostWithCommentsCount> page);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", source = "id", ignore = true)
    @Mapping(target = "likesCount", ignore = true)
    void partialUpdate(@MappingTarget Post post, PostEditDto dto);

    @Named("toShortText")
    default String toShortText(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }

        int codePointCount = text.codePointCount(0, text.length());

        if (codePointCount <= MAX_SHORT_TEXT_SIZE) {
            return text;
        }

        int endIndex = text.offsetByCodePoints(0, MAX_SHORT_TEXT_SIZE);
        return text.substring(0, endIndex).concat("...");
    }
}
