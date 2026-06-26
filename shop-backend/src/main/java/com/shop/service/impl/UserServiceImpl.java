package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.dto.LoginDTO;
import com.shop.dto.RegisterDTO;
import com.shop.dto.ResetPasswordDTO;
import com.shop.entity.User;
import com.shop.mapper.UserMapper;
import com.shop.service.UserService;
import com.shop.util.JwtUtil;
import com.shop.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterDTO dto) {
        // 检查用户名唯一
        Long usernameCount = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (usernameCount > 0) {
            throw new RuntimeException("用户名已存在");
        }
        // 检查邮箱唯一
        Long emailCount = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail()));
        if (emailCount > 0) {
            throw new RuntimeException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword()); // 明文存储
        user.setEmail(dto.getEmail());
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRole(0);
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername())
                .eq(User::getDeleted, 0));

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        if (!dto.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", vo);
        return result;
    }

    @Override
    public void resetPassword(ResetPasswordDTO dto) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername())
                .eq(User::getEmail, dto.getEmail())
                .eq(User::getDeleted, 0));
        if (user == null) {
            throw new RuntimeException("用户名与邮箱不匹配");
        }
        user.setPassword(dto.getNewPassword()); // 明文存储
        userMapper.updateById(user);
    }

    @Override
    public void deleteAccount(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setDeleted(1);
        userMapper.updateById(user);
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateUserInfo(Long userId, User updateUser) {
        updateUser.setId(userId);
        updateUser.setPassword(null);   // 不允许在此接口修改密码
        updateUser.setRole(null);       // 不允许修改角色
        updateUser.setDeleted(null);
        userMapper.updateById(updateUser);
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }
}
