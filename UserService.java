package com.ty.spring.service;

import com.ty.spring.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    User findByUsername(String username);

    User save(User user);

    boolean existsByUsername(String username); // add this
}
