package com.wandersync.web;

import com.wandersync.config.AppUserDetails;
import com.wandersync.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    /** Placeholder landing page. E2 will list the user's trips here. */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal AppUserDetails principal, Model model) {
        model.addAttribute("displayName", userService.getById(principal.getId()).getDisplayName());
        return "dashboard";
    }
}
