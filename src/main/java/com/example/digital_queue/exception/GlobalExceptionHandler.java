package com.example.digital_queue.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchResourceException.class)
    public String handleNotFound(NoSuchResourceException ex, Model model) {
        model.addAttribute("errorTitle", "Ресурс не знайдено");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("errorTitle", "Доступ заборонено");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBadRequest(IllegalArgumentException ex, Model model) {
        model.addAttribute("errorTitle", "Некоректний запит");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler({AlreadyInQueueException.class, QueueClosedException.class})
    public String handleQueueBusinessExceptions(RuntimeException ex, Model model) {
        model.addAttribute("errorTitle", "Помилка операції з чергою");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
}