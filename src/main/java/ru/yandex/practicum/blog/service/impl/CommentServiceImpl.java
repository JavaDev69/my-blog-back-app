package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.mapper.CommentMapper;
import ru.yandex.practicum.blog.model.Comment;
import ru.yandex.practicum.blog.repository.CommentRepository;
import ru.yandex.practicum.blog.repository.PostRepository;
import ru.yandex.practicum.blog.service.CommentService;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 18:19
 * @project my-blog-back-app
 */
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper mapper;
    private final PostRepository postRepository;


    @Override
    public List<CommentDto> findAllByPostId(Long postId) {
        checkExistPostById(postId);
        List<Comment> allByPostId = commentRepository.findAllByPostId(postId);

        return mapper.toDto(allByPostId);
    }

    @Override
    public CommentDto findById(Long postId, Long commentId) {
        checkExistPostById(postId);
        Comment comment = getCommentThrowNotFoundException(postId, commentId);

        return mapper.toDto(comment);
    }

    @Transactional
    @Override
    public CommentDto addComment(Long postId, CommentCreateDto createDto) {
        checkExistPostById(postId);
        Comment entity = mapper.toEntity(createDto);
        Comment saved = commentRepository.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public CommentDto editComment(Long postId, Long commentId, CommentDto editDto) {
        checkExistPostById(postId);
        Comment comment = getCommentThrowNotFoundException(postId, commentId);
        comment.setText(editDto.text());
        Comment saved = commentRepository.save(comment);

        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public void deleteComment(Long postId, Long commentId) {
        checkExistPostById(postId);
        int updatedRow = commentRepository.deleteByIdAndPostId(commentId, postId);

        if (updatedRow == 0) {
            throw new CommentNotFoundException(postId, commentId);
        }
    }

    private Comment getCommentThrowNotFoundException(Long postId, Long commentId) {
        return commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new CommentNotFoundException(postId, commentId));

    }

    private void checkExistPostById(Long postId) {
        boolean exist = postRepository.existsById(postId);

        if (!exist) {
            throw new PostNotFoundException(postId);
        }

    }
}
