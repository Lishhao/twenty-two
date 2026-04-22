package com.travel.forum.repository;

import com.travel.forum.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    // 1. 根据作者用户名查询游记，按时间倒序
    List<Post> findByAuthorOrderByCreateTimeDesc(String author);

    // 2. 根据标题关键词模糊查询（搜索功能）
    List<Post> findByTitleContainingOrderByCreateTimeDesc(String keyword);
}