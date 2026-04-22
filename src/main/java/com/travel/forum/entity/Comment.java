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

    /**
     * 楼中楼: 父评论 ID。null 表示顶层评论。
     */
    private Long parentId;

    /**
     * 楼中楼: 回复目标用户名(可空)。
     */
    private String replyTo;

    private String author; // 评论者用户名

    @Column(columnDefinition = "TEXT")
    private String content; // 评论内容

    private LocalDateTime createTime = LocalDateTime.now();
}
