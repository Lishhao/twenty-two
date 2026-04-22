package com.travel.forum.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_comment")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long postId; // 关联的游记ID

    private String author; // 评论者用户名

    @Column(columnDefinition = "TEXT")
    private String content; // 评论内容

    private LocalDateTime createTime = LocalDateTime.now();
}