package com.wandersync.web;

import com.wandersync.User;
import com.wandersync.config.AppUserDetails;
import com.wandersync.dto.ProfileForm;
import com.wandersync.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String view(@AuthenticationPrincipal AppUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("profileForm", new ProfileForm(user.getDisplayName()));
        return "profile";
    }

    @PostMapping("/profile")
    public String update(@AuthenticationPrincipal AppUserDetails principal,
                         @Valid @ModelAttribute("profileForm") ProfileForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("email", principal.getUsername());
            return "profile";
        }
        userService.updateDisplayName(principal.getId(), form.getDisplayName());
        redirect.addFlashAttribute("success", "Display name updated.");
        return "redirect:/profile";
    }
}
