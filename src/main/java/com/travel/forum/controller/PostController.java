package com.travel.forum.controller;

import com.travel.forum.entity.Comment;
import com.travel.forum.entity.Post;
import com.travel.forum.entity.User;
import com.travel.forum.repository.CommentRepository;
import com.travel.forum.repository.PostRepository;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Controller
public class PostController {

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
        List<Post> posts = postRepository.findAll();
        Collections.reverse(posts);
        model.addAttribute("posts", posts);
        model.addAttribute("isProfile", false);
        model.addAttribute("keyword", "");
        return "index";
    }

    // 搜索接口：修复 404 和内容消失问题
    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        List<Post> results;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 有关键词：按标题搜索
            results = postRepository.findByTitleContainingOrderByCreateTimeDesc(keyword);
        } else {
            // 无关键词：显示全部（回退逻辑）
            results = postRepository.findAll();
            Collections.reverse(results);
        }

        model.addAttribute("posts", results);
        model.addAttribute("keyword", keyword);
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
    public String showPostDetail(@PathVariable Long id, Model model) {
        Post post = postRepository.findById(id).orElseThrow();
        model.addAttribute("post", post);
        model.addAttribute("comments", commentRepository.findByPostIdOrderByCreateTimeDesc(id));
        return "post_detail";
    }

    // 点赞异步接口
    @PostMapping("/post/like/{id}")
    @ResponseBody
    public Integer likePost(@PathVariable Long id) {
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
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setLocation(location);
        post.setAuthor(principal != null ? principal.getName() : "匿名");
        post.setLikeCount(0);
        if (image != null && !image.isEmpty()) {
            File folder = new File(uploadPath);
            if (!folder.exists()) folder.mkdirs();
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            image.transferTo(new File(folder.getAbsolutePath() + File.separator + fileName));
            post.setImageUrl("/images/" + fileName);
        }
        postRepository.save(post);
        return "redirect:/";
    }

    @GetMapping("/post/create")
    public String showCreatePage() { return "post_create"; }
}