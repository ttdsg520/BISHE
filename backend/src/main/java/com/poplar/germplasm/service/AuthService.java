package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.SysUser;
import com.poplar.germplasm.mapper.SysUserMapper;
import com.poplar.germplasm.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public Map<String, Object> login(String username, String password) {
        SysUser u = userMapper.findByUsername(username);
        if (u == null || !passwordEncoder.matches(password, u.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", u.getRole());
        claims.put("uid", u.getId());
        String token = jwtUtils.createToken(username, claims);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", username);
        data.put("role", u.getRole());
        return data;
    }

    public void register(String username, String password, String email) {
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole("USER");
        u.setEmail(email);
        userMapper.insert(u);
    }
}
