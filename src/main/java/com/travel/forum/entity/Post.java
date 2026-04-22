package com.travel.forum.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_post")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String location;

    private String author;

    private String imageUrl;

    // 新增：点赞数，初始值为 0
    private Integer likeCount = 0;

    private LocalDateTime createTime = LocalDateTime.now();
}