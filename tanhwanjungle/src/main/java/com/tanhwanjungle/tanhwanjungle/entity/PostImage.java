package com.tanhwanjungle.tanhwanjungle.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "post_images")
public class PostImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 실제 클라이언트에 제공할 경로(예: /uploads/uuid.jpg 또는 S3 URL)
    @Column(name = "file_path", nullable = false, length = 1024)
    private String filePath;

    private Integer seq = 0;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ManyToOne으로 Post와 연관 (Post.addImage 에서 setPost 사용)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    // ---------------- constructors ----------------
    public PostImage() {}

    // ---------------- getters / setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Integer getSeq() { return seq; }
    public void setSeq(Integer seq) { this.seq = seq; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Post getPost() { return post; }

    // 이 메서드는 PostService 또는 Post.addImage에서 사용됩니다.
    public void setPost(Post post) { this.post = post; }
}
