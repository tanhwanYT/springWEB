package com.tanhwanjungle.tanhwanjungle.service;

import com.tanhwanjungle.tanhwanjungle.entity.Post;
import com.tanhwanjungle.tanhwanjungle.entity.PostImage;
import com.tanhwanjungle.tanhwanjungle.entity.PostLike;
import com.tanhwanjungle.tanhwanjungle.repository.PostRepository;
import com.tanhwanjungle.tanhwanjungle.repository.PostImageRepository;
import com.tanhwanjungle.tanhwanjungle.repository.PostLikeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private final PostRepository postRepo;
    private final PostImageRepository imageRepo;
    private final PostLikeRepository likeRepo;

    public PostService(PostRepository postRepo, PostImageRepository imageRepo, PostLikeRepository likeRepo) {
        this.postRepo = postRepo;
        this.imageRepo = imageRepo;
        this.likeRepo = likeRepo;
    }

    public Page<Post> listPosts(Pageable pageable) {
        return postRepo.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Optional<Post> getPost(Long id) {
        return postRepo.findById(id);
    }

    @Transactional
    public Post createPost(Post post, List<PostImage> images) {
        // Post가 cascade=ALL이면 post 저장시 images도 함께 저장되지만,
        // images에 post 참조 설정을 해줘야 함.
        Post saved = postRepo.save(post);
        if (images != null && !images.isEmpty()) {
            images.forEach(img -> {
                img.setPost(saved);
            });
            imageRepo.saveAll(images);
        }
        return saved;
    }

    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        Optional<PostLike> opt = likeRepo.findByPostIdAndUserId(postId, userId);
        if (opt.isPresent()) {
            likeRepo.delete(opt.get());
            // like_count를 posts 테이블 컬럼으로 유지하려면 업데이트
            postRepo.findById(postId).ifPresent(p -> {
                p.setLikeCount(Math.max(0, p.getLikeCount() - 1));
                postRepo.save(p);
            });
            return false;
        } else {
            PostLike pl = new PostLike();
            pl.setPostId(postId);
            pl.setUserId(userId);
            likeRepo.save(pl);
            postRepo.findById(postId).ifPresent(p -> {
                p.setLikeCount(p.getLikeCount() + 1);
                postRepo.save(p);
            });
            return true;
        }
    }

    public long countLikes(Long postId) {
        return likeRepo.countByPostId(postId);
    }
}
