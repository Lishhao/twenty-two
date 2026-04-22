package com.travel.forum.controller;

import com.travel.forum.repository.PostRepository;
import com.travel.forum.repository.ReportRepository;
import com.travel.forum.repository.UserRepository;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.entity.Report;
import com.travel.forum.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static boolean isEnabledUser(User user) {
        return user == null || user.getEnabled() == null || user.getEnabled();
    }

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ReportRepository reportRepository;

    // 后台仪表盘
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("postCount", postRepository.count());
        model.addAttribute("commentCount", commentRepository.count());

        // 获取所有帖子和用户用于管理列表
        model.addAttribute("posts", postRepository.findAllByOrderByCreateTimeDesc());
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("reports", reportRepository.findAllOrderByStatusAscCreateTimeDesc());
        return "admin_dashboard";
    }

    @PostMapping("/report/resolve/{id}")
    public String resolveReport(@PathVariable Long id, Principal principal) {
        reportRepository.findById(id).ifPresent(r -> {
            r.setStatus(Report.STATUS_RESOLVED);
            r.setHandler(principal != null ? principal.getName() : null);
            r.setHandleTime(LocalDateTime.now());
            reportRepository.save(r);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/report/reject/{id}")
    public String rejectReport(@PathVariable Long id, Principal principal) {
        reportRepository.findById(id).ifPresent(r -> {
            r.setStatus(Report.STATUS_REJECTED);
            r.setHandler(principal != null ? principal.getName() : null);
            r.setHandleTime(LocalDateTime.now());
            reportRepository.save(r);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/report/post/status/{id}")
    public String setPostStatusByReport(@PathVariable Long id,
                                        @RequestParam("status") Integer status,
                                        Principal principal) {
        reportRepository.findById(id).ifPresent(r -> {
            Long postId = r.getPostId();
            if (postId == null) return;
            if (status == null) return;
            if (status != 0 && status != 2) return;

            postRepository.findById(postId).ifPresent(p -> {
                p.setStatus(status);
                if (status != 1) {
                    // 下架/待审后不应继续置顶/加精
                    p.setSticky(false);
                    p.setFeatured(false);
                }
                postRepository.save(p);
            });

            // 作为联动处理, 默认把举报标为已处理
            r.setStatus(Report.STATUS_RESOLVED);
            r.setHandler(principal != null ? principal.getName() : null);
            r.setHandleTime(LocalDateTime.now());
            reportRepository.save(r);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/report/ban-target/{id}")
    public String banTargetUserByReport(@PathVariable Long id, Principal principal) {
        reportRepository.findById(id).ifPresent(r -> {
            String username = r.getTargetAuthor();
            if (username == null || username.trim().isEmpty()) return;

            userRepository.findByUsername(username.trim()).ifPresent(u -> {
                // 防止封禁管理员
                if ("ADMIN".equals(u.getRole())) return;
                if (isEnabledUser(u)) {
                    u.setEnabled(false);
                    userRepository.save(u);
                }
            });

            // 作为联动处理, 默认把举报标为已处理
            r.setStatus(Report.STATUS_RESOLVED);
            r.setHandler(principal != null ? principal.getName() : null);
            r.setHandleTime(LocalDateTime.now());
            reportRepository.save(r);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/post/approve/{id}")
    public String approvePost(@PathVariable Long id) {
        postRepository.findById(id).ifPresent(p -> {
            p.setStatus(1);
            postRepository.save(p);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/post/reject/{id}")
    public String rejectPost(@PathVariable Long id) {
        postRepository.findById(id).ifPresent(p -> {
            p.setStatus(2);
            postRepository.save(p);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/post/sticky/toggle/{id}")
    public String toggleSticky(@PathVariable Long id) {
        postRepository.findById(id).ifPresent(p -> {
            boolean next = !(p.getSticky() != null && p.getSticky());
            p.setSticky(next);
            postRepository.save(p);
        });
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/post/featured/toggle/{id}")
    public String toggleFeatured(@PathVariable Long id) {
        postRepository.findById(id).ifPresent(p -> {
            boolean next = !(p.getFeatured() != null && p.getFeatured());
            p.setFeatured(next);
            postRepository.save(p);
        });
        return "redirect:/admin/dashboard";
    }

    // 管理员删除帖子
    @PostMapping("/post/delete/{id}")
    public String deletePost(@PathVariable Long id) {
        postRepository.deleteById(id);
        return "redirect:/admin/dashboard";
    }

    // 管理员注销用户
    @PostMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/user/enabled/toggle/{id}")
    public String toggleUserEnabled(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            // 默认正常(null/true), 切换后为封禁(false)
            boolean next = !(u.getEnabled() == null || u.getEnabled());

            // 防止误封管理员账号导致无法进入后台
            if ("ADMIN".equals(u.getRole())) {
                return;
            }

            u.setEnabled(next);
            userRepository.save(u);
        });
        return "redirect:/admin/dashboard";
    }
}
