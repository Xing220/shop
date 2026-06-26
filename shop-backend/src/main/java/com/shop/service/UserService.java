package com.shop.service;

import com.shop.dto.LoginDTO;
import com.shop.dto.RegisterDTO;
import com.shop.dto.ResetPasswordDTO;
import com.shop.entity.User;
import com.shop.vo.UserVO;
import java.util.Map;

public interface UserService {

    /** 注册 */
    void register(RegisterDTO dto);

    /** 登录，返回token和用户信息 */
    Map<String, Object> login(LoginDTO dto);

    /** 忘记密码（通过用户名+邮箱验证后重置密码） */
    void resetPassword(ResetPasswordDTO dto);

    /** 注销账户（逻辑删除） */
    void deleteAccount(Long userId);

    /** 获取当前用户信息 */
    UserVO getUserInfo(Long userId);

    /** 更新用户信息 */
    void updateUserInfo(Long userId, User user);

    /** 根据ID获取User实体 */
    User getById(Long id);
}
