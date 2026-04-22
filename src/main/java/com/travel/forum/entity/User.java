package com.travel.forum.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;
    private String email;
    private String avatarUrl;
    private String role;

    /**
     * 账号是否可用。
     * true=正常, false=封禁。
     *
     * 注意: 历史数据在新增字段前可能为 null, 业务上按 true 处理。
     */
    private Boolean enabled;

    private LocalDateTime createTime = LocalDateTime.now();
}
