package com.tanhwanjungle.tanhwanjungle.controller;

import com.tanhwanjungle.tanhwanjungle.entity.Post;
import com.tanhwanjungle.tanhwanjungle.entity.PostImage;
import com.tanhwanjungle.tanhwanjungle.service.PostService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) { this.postService = postService; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> createPost(
            @RequestParam String title,
            @RequestParam String body,
            @RequestPart(required = false, name = "images") MultipartFile[] images
    ) throws Exception {
        Long userId = 1L; // TODO: 인증으로 대체
        Post saved = postService.createPostWithImages(userId, title, body, images);
        return Map.of("id", saved.getId(), "title", saved.getTitle(),
                "images", saved.getImages().stream().map(PostImage::getFilePath).toList());
    }
}
