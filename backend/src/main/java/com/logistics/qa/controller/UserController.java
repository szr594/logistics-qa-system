package com.logistics.qa.controller;

import com.logistics.qa.dto.LoginDTO;
import com.logistics.qa.entity.User;
import com.logistics.qa.service.UserService;
import com.logistics.qa.utils.JwtUtils;
import com.logistics.qa.utils.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());

            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getId());
            claims.put("role", user.getRole());
            String token = jwtUtils.createToken(user.getUsername(), claims);

            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", user);
            return Result.ok(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestAttribute("userId") Long userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User registered = userService.register(user);
            registered.setPassword(null);
            return Result.ok(registered);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
}
