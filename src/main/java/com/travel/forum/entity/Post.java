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

    /**
     * 帖子状态: 0=待审核, 1=已发布, 2=已驳回
     *
     * 注意: 历史数据在新增字段前可能为 null。
     */
    @Column
    private Integer status;

    /**
     * 置顶标记。
     * 注意: 历史数据在新增字段前可能为 null, 业务上按 false 处理。
     */
    @Column
    private Boolean sticky;

    /**
     * 加精标记。
     * 注意: 历史数据在新增字段前可能为 null, 业务上按 false 处理。
     */
    @Column
    private Boolean featured;

    private LocalDateTime createTime = LocalDateTime.now();
}
