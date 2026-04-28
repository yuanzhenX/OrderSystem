package com.example.board_demo.exception;

/**
 * 菜品未找到异常
 * 当尝试访问或操作不存在的菜品时抛出
 */
public class DishNotFoundException extends RuntimeException {

    /**
     * 使用默认消息构造异常
     */
    public DishNotFoundException() {
        super("菜品不存在");
    }

    /**
     * 使用自定义消息构造异常
     * @param message 异常详细信息
     */
    public DishNotFoundException(String message) {
        super(message);
    }

    /**
     * 使用自定义消息和原因构造异常
     * @param message 异常详细信息
     * @param cause 原始异常
     */
    public DishNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 使用原因构造异常
     * @param cause 原始异常
     */
    public DishNotFoundException(Throwable cause) {
        super(cause);
    }
}