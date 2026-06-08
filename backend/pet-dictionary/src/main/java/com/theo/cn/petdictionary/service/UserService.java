package com.theo.cn.petdictionary.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.theo.cn.petdictionary.common.BusinessException;
import com.theo.cn.petdictionary.common.constant.UserConstant;
import com.theo.cn.petdictionary.model.dto.UserLoginRequest;
import com.theo.cn.petdictionary.model.dto.UserRegisterRequest;
import com.theo.cn.petdictionary.model.entity.User;
import com.theo.cn.petdictionary.mapper.UserMapper;
import com.theo.cn.petdictionary.model.enums.UserRoleEnum;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(UserRegisterRequest request) {
        // 检查用户名是否已存在
        long count = count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setRole(UserRoleEnum.USER.getValue());
        save(user);

        // 返回时清除密码
        user.setPassword(null);
        return user;
    }

    public User login(UserLoginRequest request, HttpServletRequest httpServletRequest) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        user.setPassword(null);
        // 登录状态存到 session
        httpServletRequest.getSession().setAttribute(UserConstant.USER, user);
        return user;
    }

    public User getUserById(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }
}
