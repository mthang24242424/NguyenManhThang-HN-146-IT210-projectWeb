package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.UpdateProfileRequest;
import com.example.smart_healthcare.enums.Role;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.model.UserProfile;
import com.example.smart_healthcare.repository.UserProfileRepository;
import com.example.smart_healthcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;
    private final UserProfileRepository userProfileRepository;

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        prepareProfileModel(user, model, buildProfileRequest(user));
        return "patient/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") UpdateProfileRequest request,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        if (bindingResult.hasErrors()) {
            prepareProfileModel(user, model, request);
            return "patient/profile";
        }

        try {
            authService.updateProfile(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công!");
            return "redirect:/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            prepareProfileModel(user, model, request);
            return "patient/profile";
        }
    }

    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    private UpdateProfileRequest buildProfileRequest(User user) {
        UserProfile profile = userProfileRepository
                .findByUserUserId(user.getUserId())
                .orElse(new UserProfile());

        return UpdateProfileRequest.builder()
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .dob(profile.getDob())
                .gender(profile.getGender())
                .address(profile.getAddress())
                .build();
    }

    private void prepareProfileModel(User user, Model model, UpdateProfileRequest request) {
        model.addAttribute("user", user);
        model.addAttribute("profileRequest", request);
        model.addAttribute("backUrl", dashboardUrl(user.getRole()));
    }

    private String dashboardUrl(Role role) {
        return switch (role) {
            case ADMIN -> "/admin/dashboard";
            case DOCTOR -> "/doctor/dashboard";
            case PATIENT -> "/patient/dashboard";
            case PHARMACIST -> "/admin/dashboard";
        };
    }
}
