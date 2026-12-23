package com.example.authentication_system.usermanager.controllers;

import com.example.authentication_system.clientmanager.ClientBrandingService;
import com.example.authentication_system.clientmanager.ForgotPasswordForm;
import com.example.authentication_system.clientmanager.RegisterForm;
import com.example.authentication_system.clientmanager.ResetPasswordForm;
import com.example.authentication_system.usermanager.UserDirectory;
import com.example.authentication_system.usermanager.dtos.UserDTO;
import com.example.authentication_system.usermanager.exceptions.DuplicateAccountException;
import com.example.authentication_system.usermanager.services.PasswordResetService;
import com.example.authentication_system.usermanager.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

/**
 * Argus's hosted pages: sign-in, registration, password recovery, and a small landing page.
 * <p>
 * "Which app is the user signing in to?" comes from the authorization request that Spring Security saved in the
 * session when it sent the browser here (its client_id parameter). The pages never touch that saved request, so after
 * sign-in the user continues to the app. Registering or resetting a password in between does not lose it.
 */
@Controller
public class HostedUiController {

    private static final Logger log = LoggerFactory.getLogger(HostedUiController.class);

    private final UserService userService;
    private final PasswordResetService passwordResetService;
    private final UserDirectory userDirectory;
    private final ClientBrandingService branding;
    private final RequestCache requestCache = new HttpSessionRequestCache();

    public HostedUiController(UserService userService, PasswordResetService passwordResetService,
                              UserDirectory userDirectory, ClientBrandingService branding) {
        this.userService = userService;
        this.passwordResetService = passwordResetService;
        this.userDirectory = userDirectory;
        this.branding = branding;
    }

    // ---------------------------------------------------------------- sign in

    @GetMapping("/login")
    String login(HttpServletRequest request, HttpServletResponse response, Model model) {
        addBranding(request, response, model);
        return "login";
    }

    /** Where a user lands after signing in directly at Argus (no app involved). */
    @GetMapping("/")
    String home(Authentication auth, Model model) {
        userDirectory.findBySubject(auth.getName()).ifPresent(p -> {
            model.addAttribute("username", p.username());
            model.addAttribute("email", p.email());
        });
        return "home";
    }

    // --------------------------------------------------------------- register

    @GetMapping("/register")
    String registerForm(HttpServletRequest request, HttpServletResponse response, Model model) {
        model.addAttribute("form", new RegisterForm());
        addBranding(request, response, model);
        return "register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                    HttpServletRequest request, HttpServletResponse response, Model model) {
        addBranding(request, response, model);
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
        }
        if (result.hasErrors()) return "register";
        try {
            userService.register(new UserDTO(form.getUsername(), form.getPassword(), form.getEmail()));
        } catch (DuplicateAccountException e) {
            // Tells the visitor the email/username is taken. Revisit once email verification exists.
            result.reject("duplicate", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

    // ------------------------------------------------------- forgot / reset

    @GetMapping("/forgot-password")
    String forgotForm(HttpServletRequest request, HttpServletResponse response, Model model) {
        model.addAttribute("form", new ForgotPasswordForm());
        addBranding(request, response, model);
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    String forgot(@Valid @ModelAttribute("form") ForgotPasswordForm form, BindingResult result,
                  HttpServletRequest request, HttpServletResponse response, Model model) {
        addBranding(request, response, model);
        if (result.hasErrors()) return "forgot-password";
        try {
            passwordResetService.requestReset(form.getEmail().trim().toLowerCase(Locale.ROOT));
        } catch (RuntimeException e) {
            // Never let a failure (e.g. mail server down) reveal whether the account exists.
            log.warn("Password reset request failed: {}", e.getClass().getSimpleName());
        }
        model.addAttribute("sent", true);                 // same answer whether or not the account exists
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    String resetForm(@RequestParam(required = false) String token,
                     HttpServletRequest request, HttpServletResponse response, Model model) {
        ResetPasswordForm form = new ResetPasswordForm();
        form.setToken(token);
        model.addAttribute("form", form);
        model.addAttribute("invalidLink", token == null || token.isBlank());
        addBranding(request, response, model);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    String reset(@Valid @ModelAttribute("form") ResetPasswordForm form, BindingResult result,
                 HttpServletRequest request, HttpServletResponse response, Model model) {
        addBranding(request, response, model);
        if (form.getNewPassword() != null && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
        }
        if (result.hasErrors()) return "reset-password";
        try {
            passwordResetService.resetPassword(form.getToken(), form.getNewPassword());
        } catch (IllegalArgumentException e) {
            result.reject("invalidToken", "This reset link is invalid or has expired. Request a new one.");
            return "reset-password";
        }
        return "redirect:/login?reset";
    }

    // ---------------------------------------------------------------- helpers

    /** Adds the display info of the app the user is signing in to, if the saved request names one. */
    private void addBranding(HttpServletRequest request, HttpServletResponse response, Model model) {
        SavedRequest saved = requestCache.getRequest(request, response);
        if (saved == null) return;
        String[] clientIds = saved.getParameterValues("client_id");
        if (clientIds.length == 0) return;
        branding.find(clientIds[0]).ifPresent(b -> model.addAttribute("branding", b));
    }
}
