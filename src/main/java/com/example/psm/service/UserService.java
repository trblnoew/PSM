package com.example.psm.service;

import com.example.psm.domain.User;

public interface UserService {
    User register(String username, String password, String email);
    User findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
