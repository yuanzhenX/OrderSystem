package com.example.board_demo.controller;

import com.example.board_demo.entity.Food;
import com.example.board_demo.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

// 搜索控制器，处理菜品搜索请求
@Controller
@RequestMapping("/search")
public class SearchController {

    private final FoodRepository foodRepository;
    @Autowired
    public SearchController(FoodRepository foodRepository){
        this.foodRepository = foodRepository;
    }


    // 处理搜索请求 - 仅按菜品名称搜索
    @GetMapping
    public String search(@RequestParam(value = "keyword") String keyword, Model model) {
        List<Food> allFoods = foodRepository.findAll();

        // 根据关键词过滤菜品 - 仅按名称搜索
        List<Food> searchResults = allFoods.stream()
                .filter(food -> food.getName().contains(keyword))
                .toList();

        // 如果没有结果，重定向到错误页面
        if (searchResults.isEmpty()) {
            return "redirect:/search_error";
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("results", searchResults);
        // 显示菜品详细信息
        return "Customer/search_results";
    }

}