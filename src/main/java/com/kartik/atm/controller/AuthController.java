package com.kartik.atm.controller;

import com.kartik.atm.dto.RegisterRequest;
import com.kartik.atm.model.User;
import com.kartik.atm.service.UserService;
import com.kartik.atm.util.ValidationUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired private UserService userService;

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null)  model.addAttribute("error",   "Invalid credentials. Please try again.");
        if (logout != null) model.addAttribute("message", "Logged out successfully.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest req,
                           BindingResult result,
                           RedirectAttributes ra) {

        // Cross-field: passwords must match
        if (!ValidationUtils.passwordsMatch(req.getPassword(), req.getConfirmPassword())) {
            ra.addFlashAttribute("error", "Passwords do not match.");
            return "redirect:/register";
        }
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/register";
        }

        try {
            User user = User.builder()
                    .username(req.getUsername())
                    .password(req.getPassword())   // UserService encodes this
                    .email(req.getEmail())
                    .fullName(req.getFullName())
                    .phone(req.getPhone())
                    .address(req.getAddress())
                    .aadhaarNumber(req.getAadhaarNumber())
                    .panNumber(req.getPanNumber())
                    .securityQuestion(req.getSecurityQuestion())
                    .securityAnswer(req.getSecurityAnswer())
                    .build();

            userService.registerUser(user);
            ra.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";

        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }
}
