package com.example.board_demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

    @GetMapping("/search_error")
    public String showErrorPage1(Model model) {
        model.addAttribute("errorMessage", "没有找到相关菜品");
        return "Customer/error";
    }


    @GetMapping("/check_error")
    public String showErrorPage2(Model model) {
        model.addAttribute("errorMessage", "购物车没有商品，无法结算");
        return "Customer/error";
    }


    @GetMapping("/submit_error")
    public String showErrorPage3(Model model) {
        model.addAttribute("errorMessage", "提交出错啦");
        return "Customer/error";
    }


    @GetMapping("/null_error")
    public String showErrorPage4(Model model) {
        model.addAttribute("errorMessage", "空的");
        return "Customer/error";
    }
}