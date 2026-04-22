package com.travel.forum.controller;

import com.travel.forum.entity.Comment;
import com.travel.forum.entity.User;
import com.travel.forum.entity.Post;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.repository.PostRepository;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Controller
public class PostController {

    public static class CommentNode {
        private final Comment comment;
        private final List<CommentNode> children = new ArrayList<>();

        public CommentNode(Comment comment) {
            this.comment = comment;
        }

        public Comment getComment() {
            return comment;
        }

        public List<CommentNode> getChildren() {
            return children;
        }
    }

    private static List<CommentNode> buildCommentTree(List<Comment> comments) {
        Map<Long, CommentNode> byId = new LinkedHashMap<>();
        for (Comment c : comments) {
            if (c.getId() != null) {
                byId.put(c.getId(), new CommentNode(c));
            }
        }

        List<CommentNode> roots = new ArrayList<>();
        for (Comment c : comments) {
            CommentNode node = (c.getId() == null ? null : byId.get(c.getId()));
            if (node == null) continue;

            Long parentId = c.getParentId();
            if (parentId == null) {
                roots.add(node);
                continue;
            }

            CommentNode parent = byId.get(parentId);
            if (parent == null) {
                // 数据不一致时降级为顶层显示
                roots.add(node);
                continue;
            }
            parent.getChildren().add(node);
        }
        return roots;
    }

    private static boolean hasRoleAdmin(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null) return false;
        return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private static boolean isEnabledUser(User user) {
        return user == null || user.getEnabled() == null || user.getEnabled();
    }

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserRepository userRepository;

    @Value("${file.upload-path}")
    private String uploadPath;

    // 首页：显示所有动态
    @GetMapping("/")
    public String index(Model model) {
        List<Post> posts = postRepository.findPublicPostsOrderByCreateTimeDesc();
        model.addAttribute("posts", posts);
        model.addAttribute("isProfile", false);
        model.addAttribute("keyword", "");
        return "index";
    }

    // 搜索接口：修复 404 和内容消失问题
    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        String kw = (keyword == null ? "" : keyword.trim());
        List<Post> results;
        if (!kw.isEmpty()) {
            // 有关键词：按标题搜索
            results = postRepository.searchPublicPostsByTitleOrderByCreateTimeDesc(kw);
        } else {
            // 无关键词：显示全部（回退逻辑）
            results = postRepository.findPublicPostsOrderByCreateTimeDesc();
        }

        model.addAttribute("posts", results);
        model.addAttribute("keyword", kw);
        model.addAttribute("isProfile", false);
        return "index";
    }

    // 个人中心
    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        String username = principal.getName();
        model.addAttribute("posts", postRepository.findByAuthorOrderByCreateTimeDesc(username));
        userRepository.findByUsername(username).ifPresent(u -> model.addAttribute("userAvatar", u.getAvatarUrl()));
        model.addAttribute("isProfile", true);
        model.addAttribute("keyword", "");
        return "index";
    }

    // 详情页
    @GetMapping("/post/{id}")
    public String showPostDetail(@PathVariable Long id, Model model, Principal principal) {
        Post post = postRepository.findById(id).orElseThrow();

        Integer status = post.getStatus();
        int effectiveStatus = (status == null ? 1 : status);

        // 未发布的帖子仅作者或管理员可见
        if (effectiveStatus != 1) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = hasRoleAdmin(auth);
            boolean isAuthor = (principal != null && principal.getName() != null && principal.getName().equals(post.getAuthor()));
            if (!isAdmin && !isAuthor) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        }

        model.addAttribute("post", post);
        List<Comment> comments = commentRepository.findByPostIdOrderByCreateTimeAsc(id);
        model.addAttribute("commentTree", buildCommentTree(comments));
        return "post_detail";
    }

    // 点赞异步接口
    @PostMapping("/post/like/{id}")
    @ResponseBody
    public Integer likePost(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return postRepository.findById(id).map(p -> {
            int likes = (p.getLikeCount() == null ? 0 : p.getLikeCount()) + 1;
            p.setLikeCount(likes);
            postRepository.save(p);
            return likes;
        }).orElse(0);
    }

    // 发布游记
    @PostMapping("/post/save")
    public String savePost(@RequestParam String title, @RequestParam String content, @RequestParam String location,
                           @RequestParam("image") MultipartFile image, Principal principal) throws IOException {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setLocation(location);
        post.setAuthor(principal.getName());
        post.setLikeCount(0);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = hasRoleAdmin(auth);
        // 普通用户发布默认待审核; 管理员发布默认已发布
        post.setStatus(isAdmin ? 1 : 0);

        // 普通用户发布默认不置顶/不加精
        post.setSticky(false);
        post.setFeatured(false);

        if (image != null && !image.isEmpty()) {
            File folder = new File(uploadPath);
            if (!folder.exists()) folder.mkdirs();
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            image.transferTo(new File(folder.getAbsolutePath() + File.separator + fileName));
            post.setImageUrl("/images/" + fileName);
        }
        postRepository.save(post);

        if (!isAdmin) {
            // 待审核帖子不会出现在首页, 直接带用户去个人中心更符合预期
            return "redirect:/profile";
        }
        return "redirect:/";
    }

    @GetMapping("/post/create")
    public String showCreatePage(Principal principal) {
        if (principal == null) return "redirect:/login";
        User u = userRepository.findByUsername(principal.getName()).orElse(null);
        if (u != null && !isEnabledUser(u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return "post_create";
    }
}
