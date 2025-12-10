package com.tanhwanjungle.tanhwanjungle.controller;

import com.tanhwanjungle.tanhwanjungle.entity.Post;
import com.tanhwanjungle.tanhwanjungle.entity.PostImage;
import com.tanhwanjungle.tanhwanjungle.entity.PostLike;
import com.tanhwanjungle.tanhwanjungle.repository.PostImageRepository;
import com.tanhwanjungle.tanhwanjungle.repository.PostLikeRepository;
import com.tanhwanjungle.tanhwanjungle.repository.PostRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostRepository postRepo;
    private final PostImageRepository imgRepo;
    private final PostLikeRepository likeRepo;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public PostController(PostRepository postRepo, PostImageRepository imgRepo, PostLikeRepository likeRepo){
        this.postRepo = postRepo;
        this.imgRepo = imgRepo;
        this.likeRepo = likeRepo;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> createPost(
            @RequestParam String title,
            @RequestParam String body,
            @RequestPart(required=false) MultipartFile[] images
            /*, Principal principal 혹은 @AuthenticationPrincipal 사용하여 userId 얻기 */) throws Exception {

        Long userId = 1L; // 임시: 실제는 인증에서 얻을 것

        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(title);
        post.setBody(body);
        post = postRepo.save(post);

        if (images != null && images.length > 0) {
            Files.createDirectories(Paths.get(uploadDir));
            List<PostImage> saved = new ArrayList<>();
            int i = 0;
            for (MultipartFile mf : images) {
                if (mf.isEmpty()) continue;
                String ext = Optional.ofNullable(mf.getOriginalFilename())
                        .filter(n -> n.contains("."))
                        .map(n -> n.substring(n.lastIndexOf('.'))).orElse("");
                String fname = UUID.randomUUID().toString() + ext;
                Path dest = Paths.get(uploadDir).resolve(fname);
                mf.transferTo(dest);
                PostImage pi = new PostImage();
                pi.setFilePath("/uploads/" + fname); // 클라이언트에게 제공할 URL 경로
                pi.setSeq(i++);
                pi.setPost(post);
                saved.add(pi);
            }
            imgRepo.saveAll(saved);
        }

        return Map.of("id", post.getId(), "title", post.getTitle());
    }

    @PostMapping("/{id}/like")
    public Map<String, Object> toggleLike(@PathVariable Long id /*, Principal principal */) {
        Long userId = 1L; // 임시
        Optional<PostLike> existing = likeRepo.findByPostIdAndUserId(id, userId);
        boolean liked;
        if (existing.isPresent()) {
            likeRepo.delete(existing.get());
            liked = false;
        } else {
            PostLike pl = new PostLike();
            pl.setPostId(id); pl.setUserId(userId);
            likeRepo.save(pl);
            liked = true;
        }
        long likeCount = likeRepo.countByPostId(id);
        // posts.like_count 컬럼을 유지하려면 업데이트 쿼리로 반영 가능
        return Map.of("liked", liked, "like_count", likeCount);
    }
}