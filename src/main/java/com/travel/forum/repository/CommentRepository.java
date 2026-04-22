package com.travel.forum.repository;

import com.travel.forum.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    // 关键：根据游记ID找出该游记下的所有评论，并按时间排序
    List<Comment> findByPostIdOrderByCreateTimeDesc(Long postId);
}