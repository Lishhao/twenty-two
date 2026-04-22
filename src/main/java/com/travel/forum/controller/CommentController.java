package com.travel.forum.controller;

import com.travel.forum.entity.Comment;
import com.travel.forum.entity.Post;
import com.travel.forum.entity.User;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.repository.PostRepository;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Controller
public class CommentController {

     private static boolean hasRoleAdmin(Authentication authentication) {
         if (authentication == null || authentication.getAuthorities() == null) return false;
         return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
     }

     private static boolean isEnabledUser(User user) {
         return user == null || user.getEnabled() == null || user.getEnabled();
     }

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/post/{postId}/comment")
    public String addComment(@PathVariable Long postId,
                             @RequestParam String content,
                             @RequestParam(required = false) Long parentId,
                             Principal principal) {

        // 检查用户是否登录
        if (principal == null) {
            return "redirect:/login";
        }

        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        // 检查帖子是否存在
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null) {
            return "redirect:/";
        }

        Integer status = post.getStatus();
        int effectiveStatus = (status == null ? 1 : status);
        // 未发布帖子仅作者或管理员可评论
        if (effectiveStatus != 1) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = hasRoleAdmin(auth);
            boolean isAuthor = principal.getName() != null && principal.getName().equals(post.getAuthor());
            if (!isAdmin && !isAuthor) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        }

        // 创建评论
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthor(principal.getName());  // ✅ 从 Principal 获取用户名
        comment.setContent(content);

        // 楼中楼: 校验 parentId 并补齐 replyTo
        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId).orElse(null);
            if (parent == null || parent.getPostId() == null || !parent.getPostId().equals(postId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            comment.setParentId(parentId);
            comment.setReplyTo(parent.getAuthor());
        }

        commentRepository.save(comment);

        return "redirect:/post/" + postId;
    }
}
