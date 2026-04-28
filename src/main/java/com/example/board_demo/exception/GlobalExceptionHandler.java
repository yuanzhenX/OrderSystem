package com.example.board_demo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 全局异常处理器。
 *
 * <p>统一捕获项目中抛出的业务异常，转发到错误视图，避免异常处理逻辑散落在各 Controller 中。
 * 返回 Thymeleaf 视图（Customer/error）而非 JSON，与现有 MVC 风格一致。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ─── 404 类异常 ──────────────────────────────────────────

    @ExceptionHandler(DishNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleDishNotFound(DishNotFoundException e, Model model) {
        logger.warn("[DishNotFound] {}", e.getMessage());
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleOrderNotFound(OrderNotFoundException e, Model model) {
        logger.warn("[OrderNotFound] {}", e.getMessage());
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUserNotFound(UserNotFoundException e, Model model) {
        logger.warn("[UserNotFound] {}", e.getMessage());
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    // ─── 400 类异常 ──────────────────────────────────────────

    @ExceptionHandler(InvalidOrderStatusException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidOrderStatus(InvalidOrderStatusException e, Model model) {
        logger.warn("[InvalidOrderStatus] {}", e.getMessage());
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    @ExceptionHandler(InvalidOrderTypeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidOrderType(InvalidOrderTypeException e, Model model) {
        logger.warn("[InvalidOrderType] {}", e.getMessage());
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleAuthentication(AuthenticationException e, Model model) {
        logger.warn("[AuthenticationFailed] {}", e.getMessage());
        model.addAttribute("errorCode", 401);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(IllegalArgumentException e, Model model) {
        logger.warn("[IllegalArgument] {}", e.getMessage());
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", e.getMessage());
        return "Customer/error";
    }

    // ─── 兜底：500 未知异常 ───────────────────────────────────

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception e, Model model) {
        logger.error("[UnhandledException] {}", e.getMessage(), e);
        model.addAttribute("errorCode", 500);
        model.addAttribute("errorMessage", "系统内部错误，请稍后再试");
        return "Customer/error";
    }
}
