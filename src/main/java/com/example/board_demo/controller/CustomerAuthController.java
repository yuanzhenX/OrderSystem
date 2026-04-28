package com.example.board_demo.controller;

import com.example.board_demo.dto.validation.request.LoginForm;
import com.example.board_demo.dto.validation.request.ProfileUpdateForm;
import com.example.board_demo.dto.validation.request.RegisterForm;
import com.example.board_demo.entity.Customer;
import com.example.board_demo.service.AuthService;
import com.example.board_demo.util.SessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.util.List;

@Controller
@RequestMapping("/customer/auth")
public class CustomerAuthController {
    private static final Logger logger = LoggerFactory.getLogger(CustomerAuthController.class);
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final SessionContext sessionContext;

    public CustomerAuthController(AuthService authService, PasswordEncoder passwordEncoder,
                                  SessionContext sessionContext) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.sessionContext = sessionContext;
    }


    @GetMapping("/login")
    public String showLoginPage(Model model) {
        if (!model.containsAttribute("LoginForm")) {
            model.addAttribute("LoginForm", new LoginForm());
        }
        return "Customer/login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("LoginForm") LoginForm loginForm,
            BindingResult bindingResult,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes){

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.LoginForm", bindingResult);
            redirectAttributes.addFlashAttribute("LoginForm", loginForm);
            return "redirect:/customer/auth/login";
        }

        try {
            Customer customer = authService.authenticate(loginForm.getAccount(), loginForm.getPassword());
            if (customer != null) {
                // 1. 创建认证对象
                List<GrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + customer.getUser().getRole().name()));

                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        customer.getUser().getAccount(),
                        null,
                        authorities);

                // 2. 设置安全上下文
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);

                // 3. 保存到会话
                HttpSession session = request.getSession(true);
                session.setAttribute("SPRING_SECURITY_CONTEXT", context);

                return "redirect:/food/list";
            } else {
                redirectAttributes.addFlashAttribute("error", "账号或密码错误");
                return "redirect:/customer/auth/login";
            }
        } catch (Exception e) {
            logger.error("登录过程中发生错误", e);
            redirectAttributes.addFlashAttribute("error", "系统错误，请稍后再试");
            return "redirect:/customer/auth/login";
        }
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        if (!model.containsAttribute("RegisterForm")) {
            model.addAttribute("RegisterForm", new RegisterForm());
        }
        return "Customer/register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("RegisterForm") RegisterForm registerForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            logger.warn("注册表单验证失败: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.RegisterForm", bindingResult);
            redirectAttributes.addFlashAttribute("RegisterForm", registerForm);
            return "redirect:/customer/auth/register";
        }

        try {
            boolean success = authService.register(
                    registerForm.getAccount(),
                    registerForm.getUsername(),
                    registerForm.getPassword(),
                    registerForm.getPhone(),
                    registerForm.getAddress());

            if (success) {
                redirectAttributes.addFlashAttribute("success", "注册成功！请登录");
                return "redirect:/customer/auth/login";
            } else {
                redirectAttributes.addFlashAttribute("error", "账号已存在");
                redirectAttributes.addFlashAttribute("RegisterForm", registerForm);
                return "redirect:/customer/auth/register";
            }
        } catch (Exception e) {
            logger.error("注册过程中发生错误", e);
            redirectAttributes.addFlashAttribute("error", "系统错误，请稍后再试");
            redirectAttributes.addFlashAttribute("RegisterForm", registerForm);
            return "redirect:/customer/auth/register";
        }
    }

    // 显示编辑个人资料页面
    @GetMapping("/profile/edit")
    public String showEditProfilePage(Model model) {
        String username = sessionContext.getCurrentAccount();

        // 获取当前用户信息
        Customer customer = authService.getCustomerByAccount(username);
        if (customer == null) {
            return "redirect:/food/list";   //如果失败，返回主界面
        }

        model.addAttribute("customer", customer);   //将用户加入模型中
        // 如果模型中没有UpdateProfileForm，则创建一个并填充当前用户数据
        if (!model.containsAttribute("updateProfileForm")) {
            ProfileUpdateForm form = new ProfileUpdateForm();
            form.setUsername(customer.getUser().getUsername());
            form.setPhone(customer.getUser().getPhone());
            form.setAddress(customer.getAddress());
            model.addAttribute("updateProfileForm", form);
        }

        return "Customer/edit_profile";
    }

    // 处理个人资料更新
    @PostMapping("/profile/update")
    public String updateProfile(
            @ModelAttribute("updateProfileForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        String account = sessionContext.getCurrentAccount();
        Customer currentUser = authService.getCustomerByAccount(account);
        // 用户名/电话/地址：空值保持原内容
        if (!StringUtils.hasText(form.getUsername())) form.setUsername(currentUser.getUser().getUsername());
        if (!StringUtils.hasText(form.getPhone())) form.setPhone(currentUser.getUser().getPhone());
        if (!StringUtils.hasText(form.getAddress())) form.setAddress(currentUser.getAddress());

        // 密码修改逻辑
        if (StringUtils.hasText(form.getNewPassword())) {
            // 必须提供原密码
            if (!StringUtils.hasText(form.getOldPassword())) {
                bindingResult.rejectValue("oldPassword", "NotEmpty", "修改密码需要提供原密码");
            }
            // 原密码必须正确
            else if (!passwordEncoder.matches(form.getOldPassword(), currentUser.getUser().getPassword())) {
                bindingResult.rejectValue("oldPassword", "Invalid", "原密码不正确");
            }
            // 新密码不能与旧密码相同
            else if (form.getNewPassword().equals(form.getOldPassword())) {
                bindingResult.rejectValue("newPassword", "SameAsOld", "新密码不能与旧密码相同");
            }
            // 确认密码必须匹配
            else if (!form.getNewPassword().equals(form.getConfirmPassword())) {
                bindingResult.rejectValue("confirmPassword", "NotMatch", "两次输入的密码不一致");
            }
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + "updateProfileForm", bindingResult);
            redirectAttributes.addFlashAttribute("updateProfileForm", form);
            return "redirect:/customer/auth/profile/edit";
        }

        boolean success = authService.updateProfile(
                account,
                form.getUsername(),
                form.getPhone(),
                form.getOldPassword(),
                form.getNewPassword(),
                form.getAddress());

        if (success) {
            redirectAttributes.addFlashAttribute("success", "更新成功");
            // 更新SecurityContext中的用户名
            if (!form.getUsername().equals(currentUser.getUser().getUsername())) {
                updateAuthenticationUsername(SecurityContextHolder.getContext().getAuthentication(), form.getUsername());
            }
            sessionContext.saveCustomerToSession(session, currentUser);
            return "redirect:/food/list";
        } else {
            redirectAttributes.addFlashAttribute("error", "更新失败");
            return "redirect:/customer/auth/profile/edit";
        }
    }

    private void updateAuthenticationUsername(Authentication oldAuth, String newUsername) {
        // 创建新的认证对象
        UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                newUsername,
                oldAuth.getCredentials(),
                oldAuth.getAuthorities()
        );

        // 如果需要，可以复制details
        newAuth.setDetails(oldAuth.getDetails());

        // 更新SecurityContext
        SecurityContextHolder.getContext().setAuthentication(newAuth);
    }
}