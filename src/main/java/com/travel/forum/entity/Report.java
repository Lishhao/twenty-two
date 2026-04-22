package com.travel.forum.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_report")
public class Report {
    public static final int TARGET_POST = 1;
    public static final int TARGET_COMMENT = 2;

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_RESOLVED = 1;
    public static final int STATUS_REJECTED = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 1=帖子, 2=评论 */
    @Column(nullable = false)
    private Integer targetType;

    /** 被举报帖子 ID (targetType=1) */
    private Long postId;

    /** 被举报评论 ID (targetType=2) */
    private Long commentId;

    /** 方便后台展示/跳转 */
    private String targetAuthor;

    /** 举报人用户名 */
    @Column(nullable = false)
    private String reporter;

    @Column(columnDefinition = "TEXT")
    private String reason;

    /** 0=待处理, 1=已处理, 2=已驳回 */
    @Column(nullable = false)
    private Integer status = STATUS_PENDING;

    /** 处理人(管理员) */
    private String handler;

    private LocalDateTime handleTime;

    private LocalDateTime createTime = LocalDateTime.now();
}
