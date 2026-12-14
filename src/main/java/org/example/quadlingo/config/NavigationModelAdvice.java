package org.example.quadlingo.config;

import org.example.quadlingo.service.UserService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavigationModelAdvice {
    private final UserService userService;

    public NavigationModelAdvice(UserService userService) { this.userService = userService; }

    @ModelAttribute
    public void addNavigationRole(Model model) {
        model.addAttribute("isAdmin", userService.isAdmin());
        model.addAttribute("navigationUser", userService.getCurrentUser());
    }
}
