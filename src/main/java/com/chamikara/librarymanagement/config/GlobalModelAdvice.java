package com.chamikara.librarymanagement.config;

import com.chamikara.librarymanagement.entity.User;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserService userService;
    private final LoanService loanService;

    public GlobalModelAdvice(UserService userService, LoanService loanService) {
        this.userService = userService;
        this.loanService = loanService;
    }

    @ModelAttribute
    public void addGlobalAttributes(Authentication authentication, org.springframework.ui.Model model,
                                    HttpServletRequest request) {
        model.addAttribute("currentPath", request.getRequestURI());
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            User user = userService.findByEmail(authentication.getName());
            String staffName = user != null ? user.getFullName() : authentication.getName();
            model.addAttribute("staffName", staffName);
            model.addAttribute("staffInitials", getInitials(staffName));
            model.addAttribute("headerDate", LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")));
            if (!model.containsAttribute("overdueCount")) {
                model.addAttribute("overdueCount", loanService.countOverdueLoans());
            }
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) {
            return "U";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return parts[0].substring(0, 1).toUpperCase();
    }
}
