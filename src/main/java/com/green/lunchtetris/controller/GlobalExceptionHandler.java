package com.green.lunchtetris.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * ✅ 사용자에게 스택트레이스 대신 '메시지' 중심의 오류 화면을 보여준다.
 * - IllegalArgumentException: 잘못된 요청 파라미터/존재하지 않는 리소스
 * - IllegalStateException: 현재 상태에서 수행할 수 없는 동작(예: 이미 사용된 결제로 예약)
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String handleKnown(RuntimeException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/custom";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnknown(Exception ex, Model model) {
        model.addAttribute("message", "예상치 못한 오류가 발생했습니다: " + ex.getClass().getSimpleName());
        return "error/custom";
    }
}
