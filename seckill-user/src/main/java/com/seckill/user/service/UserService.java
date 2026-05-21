package com.seckill.user.service;

import com.seckill.user.entity.User;

import java.util.List;

public interface UserService {

    List<User> list();

    User login(String username, String password);

    User getById(Long id);

    String generateToken(User user);

    Long validateToken(String token);

    boolean register(User user);
}
