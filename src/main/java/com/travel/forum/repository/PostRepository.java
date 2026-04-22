package com.travel.forum.repository;

import com.travel.forum.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    // 1. 根据作者用户名查询游记，按时间倒序
    List<Post> findByAuthorOrderByCreateTimeDesc(String author);

    // 2. 根据标题关键词模糊查询（搜索功能）
    List<Post> findByTitleContainingOrderByCreateTimeDesc(String keyword);

    // 首页/搜索仅展示已发布的帖子。兼容历史数据: status 为 null 视为已发布。
    @Query("select p from Post p where (p.status = 1 or p.status is null) order by coalesce(p.sticky, false) desc, coalesce(p.featured, false) desc, p.createTime desc")
    List<Post> findPublicPostsOrderByCreateTimeDesc();

    @Query("select p from Post p where (p.status = 1 or p.status is null) and p.title like %:keyword% order by coalesce(p.sticky, false) desc, coalesce(p.featured, false) desc, p.createTime desc")
    List<Post> searchPublicPostsByTitleOrderByCreateTimeDesc(@Param("keyword") String keyword);

    List<Post> findAllByOrderByCreateTimeDesc();
}
