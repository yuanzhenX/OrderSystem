package com.example.board_demo.util;

import com.example.board_demo.entity.Customer;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Session / 认证上下文工具类。
 *
 * <p>统一管理当前登录用户的获取逻辑，Controller 不再直接操作 SecurityContextHolder 或 HttpSession，
 * 降低业务代码与 Spring Security 的耦合度。
 */
@Component
public class SessionContext {

    private static final String CURRENT_CUSTOMER_KEY = "currentCustomer";

    /**
     * 获取当前 Spring Security 认证对象中的账号名（Principal name）。
     *
     * @return 账号名，未认证时返回 null
     */
    public String getCurrentAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return auth.getName();
    }

    /**
     * 从 Session 中获取当前顾客对象（快速读取，不触发数据库查询）。
     *
     * @param session HttpSession
     * @return Customer，未登录或 Session 中无数据时返回 null
     */
    public Customer getCustomerFromSession(HttpSession session) {
        return (Customer) session.getAttribute(CURRENT_CUSTOMER_KEY);
    }

    /**
     * 将当前顾客信息写入 Session。
     *
     * @param session  HttpSession
     * @param customer 顾客实体
     */
    public void saveCustomerToSession(HttpSession session, Customer customer) {
        session.setAttribute(CURRENT_CUSTOMER_KEY, customer);
    }

    /**
     * 清除 Session 中的顾客信息。
     *
     * @param session HttpSession
     */
    public void clearCustomerSession(HttpSession session) {
        session.removeAttribute(CURRENT_CUSTOMER_KEY);
    }
}
