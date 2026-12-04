package ru.yandex.practicum.blog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.blog.service.ImageService;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 16:05
 * @project my-blog-back-app
 */
@RequiredArgsConstructor
@RequestMapping("/api/posts/{postId}/image")
@RestController
public class PostImageController {
    private final ImageService imageService;

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void changeImageByPostId(@PathVariable("postId") Long postId,
                                    @RequestPart("image") MultipartFile image) {

        imageService.save(postId, image);
    }

    @GetMapping(produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Resource getImageByPostId(@PathVariable("postId") Long postId) {
        return imageService.getImageByPostId(postId);
    }

}
