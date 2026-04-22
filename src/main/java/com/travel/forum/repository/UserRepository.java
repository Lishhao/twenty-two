package com.travel.forum.repository;

import com.travel.forum.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // 自动生成根据用户名查找的方法，用来判断用户名是否重复
    Optional<User> findByUsername(String username);
}