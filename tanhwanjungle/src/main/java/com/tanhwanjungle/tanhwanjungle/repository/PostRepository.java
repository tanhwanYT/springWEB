package com.tanhwanjungle.tanhwanjungle.repository;

import com.tanhwanjungle.tanhwanjungle.entity.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {
    // 페치 조인으로 이미지 함께 조회 (N+1 방지)
    @EntityGraph(attributePaths = {"images"})
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"images"})
    Optional<Post> findById(Long id);
}
