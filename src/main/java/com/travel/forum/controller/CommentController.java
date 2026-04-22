package com.travel.forum.controller;

import com.travel.forum.entity.Comment;
import com.travel.forum.entity.Post;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class CommentController {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @PostMapping("/post/{postId}/comment")
    public String addComment(@PathVariable Long postId,
                             @RequestParam String content,
                             Principal principal) {

        // 检查用户是否登录
        if (principal == null) {
            return "redirect:/login";
        }

        // 检查帖子是否存在
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null) {
            return "redirect:/";
        }

        // 创建评论
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthor(principal.getName());  // ✅ 从 Principal 获取用户名
        comment.setContent(content);

        commentRepository.save(comment);

        return "redirect:/post/" + postId;
    }
}