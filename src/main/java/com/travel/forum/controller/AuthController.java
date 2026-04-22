package com.travel.forum.controller;

import com.travel.forum.entity.User;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.util.UUID;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${file.upload-path}")
    private String uploadPath;

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String username, @RequestParam String password,
                                 @RequestParam String email, Model model) {
        if (userRepository.findByUsername(username).isPresent()) {
            model.addAttribute("error", "用户名已存在");
            return "register";
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");  // ✅ 添加这一行：设置默认角色为普通用户
        user.setEnabled(true);
        userRepository.save(user);
        return "redirect:/login?success";
    }

//    @PostMapping("/register")
//    public String handleRegister(@RequestParam String username, @RequestParam String password,
//                                 @RequestParam String email, Model model) {
//        if (userRepository.findByUsername(username).isPresent()) {
//            model.addAttribute("error", "用户名已存在");
//            return "register";
//        }
//        User user = new User();
//        user.setUsername(username);
//        user.setEmail(email);
//        user.setPassword(passwordEncoder.encode(password));
//        userRepository.save(user);
//        return "redirect:/login?success";
//    }

//    // ==================== 登录处理（已帮你加好！） ====================
//    @PostMapping("/login")
//    public String handleLogin(
//            @RequestParam String username,
//            @RequestParam String password,
//            jakarta.servlet.http.HttpSession session,
//            Model model) {
//
//        java.util.Optional<User> userOpt = userRepository.findByUsername(username);
//
//        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
//            User user = userOpt.get();
//
//            // 管理员 → 进后台
//            if ("ADMIN".equals(user.getRole())) {
//                session.setAttribute("loginAdmin", user);
//                return "redirect:/admin/dashboard";
//            }
//            // 普通用户 → 进首页
//            else {
//                session.setAttribute("loginUser", user);
//                return "redirect:/";
//            }
//        }
//
//        model.addAttribute("error", "用户名或密码错误");
//        return "login";
//    }
    // =================================================================

    // --- 新增：更新头像接口 ---
    @PostMapping("/user/avatar")
    public String updateAvatar(@RequestParam("avatar") MultipartFile file, Principal principal) throws IOException {
        if (principal == null || file.isEmpty()) return "redirect:/profile";

        User user = userRepository.findByUsername(principal.getName()).orElseThrow();

        // 确保文件夹存在 (uploads/avatars/)
        File folder = new File(uploadPath + "avatars/");
        if (!folder.exists()) folder.mkdirs();

        // 保存文件
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        file.transferTo(new File(folder.getAbsolutePath() + File.separator + fileName));

        // 更新数据库路径
        user.setAvatarUrl("/images/avatars/" + fileName);
        userRepository.save(user);

        return "redirect:/profile";
    }
}
