package ru.yandex.practicum.blog.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.model.Comment;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 18:22
 * @project my-blog-back-app
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.WARN)
public interface CommentMapper {

    CommentDto toDto(Comment entity);

    @Mapping(target = "id", ignore = true)
    Comment toEntity(CommentCreateDto dto);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    List<CommentDto> toDto(List<Comment> allByPostId);

    @BeanMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    void partialUpdate(@MappingTarget Comment comment, CommentDto editDto);
}
