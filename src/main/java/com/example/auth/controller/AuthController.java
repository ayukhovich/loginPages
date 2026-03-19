package com.example.auth.controller;

import com.example.auth.dto.RegisterRequest;
import com.example.auth.entity.User;
import com.example.auth.service.DeactivationService;
import com.example.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;
    private final DeactivationService deactivationService;

    @Autowired
    public AuthController(UserService userService, DeactivationService deactivationService) {
        this.userService = userService;
        this.deactivationService = deactivationService;
    }

    @GetMapping("/login")
    public String loginPage(Model model, 
                           @RequestParam(required = false) String error,
                           @RequestParam(required = false) String logout,
                           @RequestParam(required = false) String deactivated,
                           @RequestParam(required = false) String unverified,
                           @RequestParam(required = false) String reason) {
        
        if (error != null) {
            model.addAttribute("error", "Invalid user ID or password");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        if (deactivated != null) {
            if (reason != null && !reason.isEmpty()) {
                model.addAttribute("error", reason);
            } else {
                model.addAttribute("error", "Your account has been temporarily deactivated. Please contact administrator.");
            }
        }
        if (unverified != null) {
            model.addAttribute("error", "Please verify your email address before logging in. Check your inbox for verification link.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid RegisterRequest request, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("registerRequest", request);
            return "register";
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match");
            model.addAttribute("registerRequest", request);
            return "register";
        }

        try {
            userService.registerUser(request);
            model.addAttribute("message", "Registration successful! Please check your email to verify your account.");
            return "redirect:/login?registered";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registerRequest", request);
            return "register";
        }
    }

    @GetMapping("/verify")
    public String verify(@RequestParam String token, Model model) {
        try {
            User user = userService.verifyUser(token);
            model.addAttribute("message", "Email verified successfully! You can now login.");
            return "redirect:/login?verified";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpServletRequest request) {
        String userId = request.getRemoteUser();
        if (userId != null) {
            var deactivation = deactivationService.getUserDeactivationStatus(userId);
            if (deactivation.isPresent() && deactivation.get().isCurrentlyDeactivated()) {
                return "redirect:/login?deactivated";
            }
        }
        return "dashboard";
    }
}
