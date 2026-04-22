package com.travel.forum.service;

import com.travel.forum.entity.User;
import com.travel.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("正在验证用户: " + username); // 添加调试日志

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 添加角色权限（用于区分管理员和普通用户）
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if ("ADMIN".equals(user.getRole())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        // 确保返回的是 Spring Security 标准的 User 对象
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword()) // 这里的密码必须是数据库里存的 $2a$ 开头的加密串
                .authorities(authorities)
                // enabled 为空视为正常; enabled=false 直接禁止登录
                .disabled(!(user.getEnabled() == null || user.getEnabled()))
                .build();
    }
}

//package com.travel.forum.service;
//
//import com.travel.forum.entity.User;
//import com.travel.forum.repository.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.*;
//import org.springframework.stereotype.Service;
//import java.util.ArrayList;
//import java.util.List;
//
//@Service
//public class MyUserDetailsService implements UserDetailsService {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
//
//        // 添加角色权限（用于区分管理员和普通用户）
//        List<GrantedAuthority> authorities = new ArrayList<>();
//        if ("ADMIN".equals(user.getRole())) {
//            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
//        }
//        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
//
//        return org.springframework.security.core.userdetails.User.builder()
//                .username(user.getUsername())
//                .password(user.getPassword())
//                .authorities(authorities)
//                .build();
//    }
//}
//
////@Service
////public class MyUserDetailsService implements UserDetailsService {
////
////    @Autowired
////    private UserRepository userRepository;
////
////    @Override
////    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
////        System.out.println("正在验证用户: " + username); // 添加调试日志
////
////        User user = userRepository.findByUsername(username)
////                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
////
////        // 确保返回的是 Spring Security 标准的 User 对象
////        return org.springframework.security.core.userdetails.User.builder()
////                .username(user.getUsername())
////                .password(user.getPassword()) // 这里的密码必须是数据库里存的 $2a$ 开头的加密串
////                .authorities(new ArrayList<>())
////                .build();
////    }
////}
