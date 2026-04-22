package com.travel.forum.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. 权限配置
                .authorizeHttpRequests(auth -> auth
                        // 核心：后台管理路径，目前设置为登录即可访问（豪哥专用）
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // 发布/互动需要登录
                        .requestMatchers(HttpMethod.POST, "/post/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/report/**").authenticated()
                        .requestMatchers("/post/create", "/profile").authenticated()
                        // 允许所有人访问的路径：首页、注册、登录、搜索、详情页、静态资源、上传的图片
                        .requestMatchers(HttpMethod.GET, "/", "/register", "/login", "/search", "/post/**", "/images/**", "/css/**", "/js/**").permitAll()
                        // 其他所有请求（如发布故事、点赞、评论）都需要登录
                        .anyRequest().authenticated()
                )
                // 2. 登录配置（修改了这里 ↓↓↓）
                .formLogin(form -> form
                        .loginPage("/login")              // 自定义登录页面路径
                        .loginProcessingUrl("/login")     // 表单提交的URL（必须和页面action一致）
                        .defaultSuccessUrl("/", true)     // 登录成功后跳转到首页
                        .failureUrl("/login?error=true")  // 登录失败跳转（带错误参数）
                        .permitAll()
                )
                // 3. 退出配置
                .logout(logout -> logout
                        .logoutSuccessUrl("/")            // 退出后跳转到首页
                        .permitAll()
                )
                // 4. 关闭 CSRF（为了方便测试点赞和删除的 Post 请求，实际生产环境建议开启并处理 Token）
                .csrf(csrf -> csrf.disable())
                // 允许 H2 数据库控制台（如果你以后用的话）
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    // 密码加密器：注册和登录时会自动使用它进行对比
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

//package com.travel.forum.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/", "/register", "/login", "/search", "/post/**", "/images/**", "/css/**", "/js/**").permitAll()
//                        .requestMatchers("/admin/**").authenticated()
//                        .anyRequest().authenticated()
//                )
//                // 修改这部分 ↓↓↓
//                .formLogin(form -> form
//                        .loginPage("/login")              // 自定义登录页面
//                        .loginProcessingUrl("/login")     // 表单提交的URL（必须和页面action一致）
//                        .defaultSuccessUrl("/", true)     // 登录成功跳转到首页
//                        .failureUrl("/login?error=true")  // 登录失败跳转（带错误参数）
//                        .permitAll()
//                )
//                .logout(logout -> logout
//                        .logoutSuccessUrl("/")
//                        .permitAll()
//                )
//                .csrf(csrf -> csrf.disable())
//                .headers(headers -> headers.frameOptions(frame -> frame.disable()));
//
//        return http.build();
//    }
//
////    @Bean
////    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
////        http
////                // 1. 权限配置
////                .authorizeHttpRequests(auth -> auth
////                        // 允许所有人访问的路径：首页、注册、登录、搜索、详情页、静态资源、上传的图片
////                        .requestMatchers("/", "/register", "/login", "/search", "/post/**", "/images/**", "/css/**", "/js/**").permitAll()
////                        // 核心：后台管理路径，目前设置为登录即可访问（豪哥专用）
////                        .requestMatchers("/admin/**").authenticated()
////                        // 其他所有请求（如发布故事、点赞、评论）都需要登录
////                        .anyRequest().authenticated()
////                )
////                // 2. 登录配置
////                .formLogin(form -> form
////                        .loginPage("/login")           // 自定义登录页面路径
////                        .defaultSuccessUrl("/", true)  // 登录成功后跳转到首页
////                        .permitAll()
////                )
////                // 3. 退出配置
////                .logout(logout -> logout
////                        .logoutSuccessUrl("/")         // 退出后跳转到首页
////                        .permitAll()
////                )
////                // 4. 关闭 CSRF（为了方便测试点赞和删除的 Post 请求，实际生产环境建议开启并处理 Token）
////                .csrf(csrf -> csrf.disable())
////                // 允许 H2 数据库控制台（如果你以后用的话）
////                .headers(headers -> headers.frameOptions(frame -> frame.disable()));
////
////        return http.build();
////    }
//
//    // 密码加密器：注册和登录时会自动使用它进行对比
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//}
