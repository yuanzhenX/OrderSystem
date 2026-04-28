package com.example.board_demo.service;

import com.example.board_demo.entity.Customer;

/**
 * 认证服务接口，定义用户认证、注册及资料管理能力。
 */
public interface IAuthService {

    /**
     * 顾客登录认证
     *
     * @param account  账号
     * @param password 明文密码
     * @return 认证成功返回 Customer 实体，失败返回 null
     */
    Customer authenticate(String account, String password);

    /**
     * 顾客注册
     *
     * @return 注册成功返回 true，账号已存在返回 false
     */
    boolean register(String account, String username, String password, String phone, String address);

    /**
     * 根据账号查询顾客信息
     */
    Customer getCustomerByAccount(String account);

    /**
     * 更新顾客资料（支持可选密码修改）
     */
    boolean updateProfile(String account, String username, String phone,
                          String oldPassword, String newPassword, String address);

    /**
     * 单独修改密码
     */
    boolean changePassword(String account, String oldPassword, String newPassword);

    /**
     * 商家账号认证
     */
    boolean authenticate_Merchant(String username, String password);
}
