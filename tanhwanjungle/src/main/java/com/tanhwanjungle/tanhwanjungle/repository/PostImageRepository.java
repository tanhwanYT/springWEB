package com.tanhwanjungle.tanhwanjungle.repository;

import com.tanhwanjungle.tanhwanjungle.entity.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostImageRepository extends JpaRepository<PostImage, Long> {
    List<PostImage> findByPostIdOrderBySeqAsc(Long postId);
}
