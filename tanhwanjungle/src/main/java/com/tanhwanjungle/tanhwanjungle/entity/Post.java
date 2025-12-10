package com.tanhwanjungle.tanhwanjungle.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 단순히 user id로 관리 (User와 연관관계를 걸고 싶다면 ManyToOne으로 변경)
    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    // 좋아요 카운트를 엔티티 컬럼으로 유지 (성능을 위해)
    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostImage> images = new ArrayList<>();

    // ---------------- constructors ----------------
    public Post() {}

    // ---------------- getters / setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<PostImage> getImages() { return images; }
    public void setImages(List<PostImage> images) {
        this.images.clear();
        if (images != null) {
            images.forEach(this::addImage);
        }
    }

    // 편의 메서드: 이미지 추가/삭제 시 양방향 연관관계 설정
    public void addImage(PostImage img) {
        if (img == null) return;
        images.add(img);
        img.setPost(this);
    }

    public void removeImage(PostImage img) {
        if (img == null) return;
        images.remove(img);
        img.setPost(null);
    }
}
