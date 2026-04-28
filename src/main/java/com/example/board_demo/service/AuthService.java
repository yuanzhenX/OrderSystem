package com.example.board_demo.service;


import com.example.board_demo.config.MerchantConfig;
import com.example.board_demo.entity.Customer;
import com.example.board_demo.entity.*;
import com.example.board_demo.enums.UserRole;
import com.example.board_demo.exception.AuthenticationException;
import com.example.board_demo.repository.CustomerRepository;
import com.example.board_demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService implements IAuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final MerchantConfig merchantConfig;

    @Autowired
    public AuthService(UserRepository userRepository,
                       CustomerRepository customerRepository,
                       PasswordEncoder passwordEncoder,
                       MerchantConfig merchantConfig) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.merchantConfig = merchantConfig;
    }


    @Transactional(readOnly = true)
    public Customer authenticate(String account, String password) {


        // 1. 查找用户
        Optional<User> userOpt = userRepository.findByAccount(account);
        if (userOpt.isEmpty()) {
            logger.warn("账号不存在: {}", account);
            return null;
        }

        User user = userOpt.get();

        // 2. 检查密码是否是BCrypt格式
        if (!isBCryptEncoded(user.getPassword())) {
            logger.warn("用户密码格式不正确，需要重置: {}", account);
            return null;
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            logger.warn("密码不匹配: {}", account);
            return null;
        }

        // 4. 检查用户角色
        if (user.getRole() != UserRole.CUSTOMER) {
            logger.warn("非顾客用户尝试登录: {}", account);
            return null;
        }

        // 5. 返回顾客信息
        return customerRepository.findById(user.getId()).orElse(null);
    }


    private boolean isBCryptEncoded(String password) {
        return password != null && password.startsWith("$2a$");
    }

    @Transactional
    public boolean register(String account, String username, String password,
                            String phone, String address) {
        // 1. 验证账号是否已存在
        if (userRepository.existsByAccount(account)) {
            logger.warn("注册失败，账号已存在: {}", account);
            return false;
        }

        // 2. 验证密码强度
        validatePassword(password);

        // 3. 创建并保存用户
        User user = new User();
        user.setAccount(account);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // BCrypt加密
        user.setPhone(phone);
        user.setRole(UserRole.CUSTOMER);
        User savedUser = userRepository.save(user);

        // 4. 创建并保存顾客信息
        Customer customer = new Customer();
        customer.setUser(savedUser); // 设置关联的User
        customer.setAddress(address.trim());

        customerRepository.save(customer);

        logger.info("新用户注册成功: {} ({})", username, account);
        return true;
    }

    // 密码强度验证
    private void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码必须至少6个字符");
        }
        // 可添加更多复杂度规则
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByAccount(String account) {
        Optional<User> userOpt = userRepository.findByAccount(account);
        return userOpt.flatMap(user -> customerRepository.findById(user.getId())).orElse(null);
    }
    @Transactional
    public boolean updateProfile(String account, String username, String phone,
                                 String oldPassword, String newPassword, String address) {
        try {
            // 1. 获取用户信息
            Optional<User> userOpt = userRepository.findByAccount(account);
            if (userOpt.isEmpty()) {
                logger.warn("账号不存在: {}", account);
                return false;
            }

            User user = userOpt.get();
            Optional<Customer> customerOpt = customerRepository.findById(user.getId());
            if (customerOpt.isEmpty()) {
                logger.warn("顾客信息不存在: {}", account);
                return false;
            }

            Customer customer = customerOpt.get();

            // 2. 如果有密码修改请求，验证并更新密码
            if (newPassword != null && !newPassword.isEmpty()) {
                // 验证旧密码
                if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                    logger.warn("旧密码验证失败: {}", account);
                    return false;
                }

                // 验证新密码强度
                validatePassword(newPassword);

                // 更新密码
                user.setPassword(passwordEncoder.encode(newPassword));
            }

            // 3. 更新用户基本信息
            if (username != null && !username.isEmpty()) {
                user.setUsername(username);
            }
            if (phone != null && !phone.isEmpty()) {
                user.setPhone(phone);
            }

            // 4. 更新顾客地址
            if (address != null && !address.isEmpty()) {
                customer.setAddress(address);
            }

            // 5. 保存更改
            userRepository.save(user);
            customerRepository.save(customer);

            logger.info("用户资料更新成功: {}", account);
            return true;
        } catch (Exception e) {
            logger.error("更新用户资料时出错: {}", account, e);
            return false;
        }
    }
    @Transactional
    public boolean changePassword(String account, String oldPassword, String newPassword) {
        try {
            // 1. 查找用户
            Optional<User> userOpt = userRepository.findByAccount(account);
            if (userOpt.isEmpty()) {
                logger.warn("账号不存在: {}", account);
                return false;
            }

            User user = userOpt.get();

            // 2. 验证原密码
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                logger.warn("原密码不正确: {}", account);
                return false;
            }

            // 3. 验证新密码强度
            validatePassword(newPassword);

            // 4. 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            logger.info("密码修改成功: {}", account);
            return true;
        } catch (Exception e) {
            logger.error("修改密码时出错: {}", account, e);
            return false;
        }
    }


    //商家认证
    public boolean authenticate_Merchant(String username, String password) {
        return merchantConfig.getUsername().equals(username) &&
                merchantConfig.getPassword().equals(password);
    }
}