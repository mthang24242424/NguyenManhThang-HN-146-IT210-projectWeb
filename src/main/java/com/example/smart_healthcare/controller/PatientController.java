package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.AppointmentRequest;
import com.example.smart_healthcare.dto.request.UpdateProfileRequest;
import com.example.smart_healthcare.dto.response.AppointmentResponse;
import com.example.smart_healthcare.dto.response.MedicalRecordResponse;
import com.example.smart_healthcare.model.Doctor;
import com.example.smart_healthcare.model.Specialty;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.model.UserProfile;
import com.example.smart_healthcare.repository.UserProfileRepository;
import com.example.smart_healthcare.service.AppointmentService;
import com.example.smart_healthcare.service.AuthService;
import com.example.smart_healthcare.service.PatientService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final AuthService authService;
    private final UserProfileRepository userProfileRepository;

    // Helper lấy user từ session
    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // GET /patient/dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<AppointmentResponse> appointments =
                appointmentService.getPatientAppointments(user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("appointments", appointments);
        return "patient/dashboard";
    }

    // GET /patient/profile
    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        UserProfile profile = userProfileRepository
                .findByUserUserId(user.getUserId())
                .orElse(new UserProfile());

        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .dob(profile.getDob())
                .gender(profile.getGender())
                .address(profile.getAddress())
                .build();

        model.addAttribute("user", user);
        model.addAttribute("profileRequest", request);
        return "patient/profile";
    }

    // POST /patient/profile
    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") UpdateProfileRequest request,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", getSessionUser(session));
            return "patient/profile";
        }

        User user = getSessionUser(session);
        try {
            authService.updateProfile(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công!");
            return "redirect:/patient/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "patient/profile";
        }
    }

    // GET /patient/book-appointment - Chọn thông tin đặt lịch bằng server-side rendering
    @GetMapping("/book-appointment")
    public String bookAppointmentPage(
            @RequestParam(required = false) Long specialtyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate,
            HttpSession session,
            Model model) {

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(doctorId);

        prepareBookingModel(session, model, specialtyId, doctorId, appointmentDate, request);
        return "patient/book-appointment";
    }

    // GET /patient/doctors?specialtyId=1 - Bước 2: Lấy danh sách bác sĩ theo chuyên khoa
    @GetMapping("/doctors")
    @ResponseBody
    public List<Doctor> getDoctorsBySpecialty(@RequestParam Long specialtyId) {
        return patientService.getDoctorsBySpecialty(specialtyId);
    }

    // GET /patient/available-slots?doctorId=1&date=2024-12-25T00:00:00
    // Bước 3: Lấy slot còn trống
    @GetMapping("/available-slots")
    @ResponseBody
    public List<LocalDateTime> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return appointmentService.getAvailableSlots(doctorId, date);
    }

    // POST /patient/book-appointment - Đặt lịch
    @PostMapping("/book-appointment")
    public String bookAppointment(
            @Valid @ModelAttribute("appointmentRequest") AppointmentRequest request,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            LocalDate appointmentDate = request.getAppointmentTime() != null
                    ? request.getAppointmentTime().toLocalDate()
                    : null;
            prepareBookingModel(session, model, null, request.getDoctorId(), appointmentDate, request);
            return "patient/book-appointment";
        }

        User user = getSessionUser(session);
        try {
            appointmentService.bookAppointment(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("success",
                    "Đặt lịch khám thành công!");
            return "redirect:/patient/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            LocalDate appointmentDate = request.getAppointmentTime() != null
                    ? request.getAppointmentTime().toLocalDate()
                    : null;
            prepareBookingModel(session, model, null, request.getDoctorId(), appointmentDate, request);
            return "patient/book-appointment";
        }
    }

    private void prepareBookingModel(
            HttpSession session,
            Model model,
            Long specialtyId,
            Long doctorId,
            LocalDate appointmentDate,
            AppointmentRequest request) {

        model.addAttribute("user", getSessionUser(session));
        model.addAttribute("specialties", patientService.getAllSpecialties());
        model.addAttribute("appointmentRequest", request);
        model.addAttribute("selectedSpecialtyId", specialtyId);
        model.addAttribute("selectedDoctorId", doctorId);
        model.addAttribute("selectedDate", appointmentDate);

        if (specialtyId == null && doctorId != null) {
            specialtyId = patientService.getDoctorById(doctorId).getSpecialty().getSpecialtyId();
            model.addAttribute("selectedSpecialtyId", specialtyId);
        }

        List<Doctor> doctors = specialtyId != null
                ? patientService.getDoctorsBySpecialty(specialtyId)
                : List.of();
        model.addAttribute("doctors", doctors);

        if (doctorId != null && appointmentDate != null) {
            LocalDateTime dateTime = appointmentDate.atStartOfDay();
            model.addAttribute("availableSlots",
                    appointmentService.getAvailableSlots(doctorId, dateTime));
        }
    }

    // POST /patient/cancel-appointment/{id} - Hủy lịch (CORE-09)
    @PostMapping("/cancel-appointment/{id}")
    public String cancelAppointment(@PathVariable Long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        try {
            appointmentService.cancelAppointment(id, user.getUserId());
            redirectAttributes.addFlashAttribute("success", "Hủy lịch khám thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/dashboard";
    }

    // GET /patient/medical-history - Xem lịch sử bệnh án (CORE-07)
    @GetMapping("/medical-history")
    public String medicalHistory(@RequestParam(defaultValue = "0") int page,
                                 HttpSession session,
                                 Model model) {
        User user = getSessionUser(session);
        List<MedicalRecordResponse> allRecords =
                patientService.getMedicalHistory(user.getUserId());

        int pageSize = 4;
        int totalRecords = allRecords.size();
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        int currentPage = totalPages == 0 ? 0 : Math.max(0, Math.min(page, totalPages - 1));
        int fromIndex = currentPage * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalRecords);
        List<MedicalRecordResponse> records = totalRecords == 0
                ? List.of()
                : allRecords.subList(fromIndex, toIndex);

        model.addAttribute("user", user);
        model.addAttribute("records", records);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalRecords", totalRecords);
        return "patient/medical-history";
    }
}
