package com.travel.forum.controller;

import com.travel.forum.entity.Comment;
import com.travel.forum.entity.Post;
import com.travel.forum.entity.Report;
import com.travel.forum.entity.User;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.repository.PostRepository;
import com.travel.forum.repository.ReportRepository;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Controller
public class ReportController {

    private static boolean isEnabledUser(User user) {
        return user == null || user.getEnabled() == null || user.getEnabled();
    }

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/report/post/{postId}")
    public String reportPost(@PathVariable Long postId,
                             @RequestParam(required = false) String reason,
                             Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Post post = postRepository.findById(postId).orElse(null);
        if (post == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Report r = new Report();
        r.setTargetType(Report.TARGET_POST);
        r.setPostId(postId);
        r.setTargetAuthor(post.getAuthor());
        r.setReporter(principal.getName());
        r.setReason((reason == null ? "" : reason.trim()));
        r.setStatus(Report.STATUS_PENDING);
        reportRepository.save(r);

        return "redirect:/post/" + postId;
    }

    @PostMapping("/report/comment/{commentId}")
    public String reportComment(@PathVariable Long commentId,
                                @RequestParam(required = false) String reason,
                                Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Comment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Report r = new Report();
        r.setTargetType(Report.TARGET_COMMENT);
        r.setCommentId(commentId);
        r.setPostId(comment.getPostId());
        r.setTargetAuthor(comment.getAuthor());
        r.setReporter(principal.getName());
        r.setReason((reason == null ? "" : reason.trim()));
        r.setStatus(Report.STATUS_PENDING);
        reportRepository.save(r);

        return "redirect:/post/" + comment.getPostId();
    }
}
