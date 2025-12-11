package com.tanhwanjungle.tanhwanjungle.service;

import com.tanhwanjungle.tanhwanjungle.entity.Post;
import com.tanhwanjungle.tanhwanjungle.entity.PostImage;
import com.tanhwanjungle.tanhwanjungle.repository.PostImageRepository;
import com.tanhwanjungle.tanhwanjungle.repository.PostRepository;
import com.tanhwanjungle.tanhwanjungle.service.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepo;
    private final PostImageRepository imageRepo;
    private final StorageService storageService;

    public PostService(PostRepository postRepo, PostImageRepository imageRepo, StorageService storageService) {
        this.postRepo = postRepo;
        this.imageRepo = imageRepo;
        this.storageService = storageService;
    }

    @Transactional
    public Post createPostWithImages(Long userId, String title, String body, MultipartFile[] images) throws Exception {
        Post p = new Post();
        p.setUserId(userId);
        p.setTitle(title);
        p.setBody(body);
        p.setLikeCount(0);
        Post saved = postRepo.save(p);

        if (images != null && images.length > 0) {
            List<String> urls = storageService.storeAll(images);
            List<PostImage> imgs = new ArrayList<>();
            int seq = 0;
            for (String url : urls) {
                PostImage pi = new PostImage();
                pi.setFilePath(url);
                pi.setSeq(seq++);
                pi.setPost(saved);
                imgs.add(pi);
            }
            imageRepo.saveAll(imgs);
        }
        return saved;
    }
}
