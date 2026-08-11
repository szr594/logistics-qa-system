package com.logistics.qa.service;

import com.logistics.qa.entity.User;

public interface UserService {

    User login(String username, String password);

    User register(User user);

    User getUserById(Long id);

    boolean updateUser(User user);
}
