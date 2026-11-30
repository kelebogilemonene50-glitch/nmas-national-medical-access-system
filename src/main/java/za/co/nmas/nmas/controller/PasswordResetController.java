package za.co.nmas.nmas.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import za.co.nmas.nmas.service.PasswordResetService;

@Controller
@RequestMapping("/forgot-password")
public class PasswordResetController {

    private static final String RESET_EMAIL = "NMAS_RESET_EMAIL";
    private static final String RESET_OTP = "NMAS_RESET_OTP";

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping
    public String forgotForm(HttpSession session) {
        clearResetSession(session);
        return "forgot-password";
    }

    @PostMapping
    public String sendOtp(
            @RequestParam String email,
            HttpSession session,
            Model model) {

        String normalizedEmail = email.trim().toLowerCase();

        clearResetSession(session);
        session.setAttribute(RESET_EMAIL, normalizedEmail);

        try {
            passwordResetService.generateOtp(normalizedEmail);
        } catch (RuntimeException exception) {
            // Keep the response generic to protect account privacy.
        }

        model.addAttribute("email", normalizedEmail);
        model.addAttribute(
                "message",
                "If an account exists for this email address, a reset code has been sent. Please check your inbox."
        );

        return "verify-otp";
    }

    @GetMapping("/verify")
    public String verifyForm(HttpSession session, Model model) {

        String email = (String) session.getAttribute(RESET_EMAIL);

        if (email == null) {
            return "redirect:/forgot-password";
        }

        model.addAttribute("email", email);
        model.addAttribute(
                "message",
                "If an account exists for this email address, a reset code has been sent."
        );

        return "verify-otp";
    }

    @PostMapping("/verify")
    public String verifyOtp(
            @RequestParam String otp,
            HttpSession session,
            Model model) {

        String email = (String) session.getAttribute(RESET_EMAIL);

        if (email == null) {
            return "redirect:/forgot-password";
        }

        if (!passwordResetService.verifyOtp(email, otp)) {
            model.addAttribute("email", email);
            model.addAttribute(
                    "error",
                    "The code is invalid, expired, or has reached its attempt limit."
            );
            return "verify-otp";
        }

        session.setAttribute(RESET_OTP, otp);

        return "reset-password";
    }

    @GetMapping("/reset")
    public String resetForm(HttpSession session) {

        if (session.getAttribute(RESET_EMAIL) == null
                || session.getAttribute(RESET_OTP) == null) {
            return "redirect:/forgot-password";
        }

        return "reset-password";
    }

    @PostMapping("/reset")
    public String resetPassword(
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            Model model) {

        String email = (String) session.getAttribute(RESET_EMAIL);
        String otp = (String) session.getAttribute(RESET_OTP);

        if (email == null || otp == null) {
            return "redirect:/forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "reset-password";
        }

        if (newPassword.length() < 12
                || !newPassword.matches("(?s)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,}")) {
            model.addAttribute(
                    "error",
                    "Your password must contain at least 12 characters, including uppercase letters, lowercase letters and numbers."
            );
            return "reset-password";
        }

        boolean reset = passwordResetService.resetPassword(
                email,
                otp,
                newPassword
        );

        if (!reset) {
            clearResetSession(session);
            model.addAttribute(
                    "error",
                    "Your reset code is no longer valid. Please request a new one."
            );
            return "forgot-password";
        }

        clearResetSession(session);

        return "redirect:/login?passwordReset=true";
    }

    private void clearResetSession(HttpSession session) {
        session.removeAttribute(RESET_EMAIL);
        session.removeAttribute(RESET_OTP);
    }
}