package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.MedicalRecordRequest;
import com.example.smart_healthcare.dto.response.AppointmentResponse;
import com.example.smart_healthcare.dto.response.MedicalRecordResponse;
import com.example.smart_healthcare.dto.response.PrescriptionResponse;
import com.example.smart_healthcare.model.Medicine;
import com.example.smart_healthcare.model.TestType;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.repository.MedicineRepository;
import com.example.smart_healthcare.repository.TestTypeRepository;
import com.example.smart_healthcare.service.AdminService;
import com.example.smart_healthcare.service.DoctorService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final AdminService adminService;
    private final MedicineRepository medicineRepository;
    private final TestTypeRepository testTypeRepository;

    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // GET /doctor/dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<AppointmentResponse> waitingList =
                doctorService.getWaitingPatients(user.getUserId());
        List<PrescriptionResponse> pendingPrescriptions =
                adminService.getPendingPrescriptions();

        model.addAttribute("user", user);
        model.addAttribute("waitingList", waitingList);
        model.addAttribute("pendingPrescriptions", pendingPrescriptions);
        return "doctor/dashboard";
    }

    // GET /doctor/examine/{appointmentId} - Trang khám bệnh
    @GetMapping("/examine/{appointmentId}")
    public String examinePage(@PathVariable Long appointmentId,
                              HttpSession session,
                              Model model) {
        User user = getSessionUser(session);
        try {
            doctorService.validateDoctorCanExamine(appointmentId, user.getUserId());
        } catch (RuntimeException e) {
            model.addAttribute("user", user);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("waitingList", doctorService.getWaitingPatients(user.getUserId()));
            return "doctor/dashboard";
        }

        // Lấy danh sách thuốc để bác sĩ chọn
        List<Medicine> medicines = medicineRepository.findAllActive();

        // Lấy danh sách loại xét nghiệm
        List<TestType> testTypes = testTypeRepository.findAll();

        MedicalRecordRequest request = new MedicalRecordRequest();
        request.setAppointmentId(appointmentId);

        model.addAttribute("user", user);
        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("appointmentInfo",
                doctorService.getAppointmentForExamination(appointmentId, user.getUserId()));
        model.addAttribute("medicines", medicines);
        model.addAttribute("testTypes", testTypes);
        model.addAttribute("medicalRecordRequest", request);
        return "doctor/examine";
    }

    // POST /doctor/examine - Lưu kết quả khám (CORE-06)
    @PostMapping("/examine")
    public String saveExamination(
            @Valid @ModelAttribute("medicalRecordRequest") MedicalRecordRequest request,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            User user = getSessionUser(session);
            model.addAttribute("user", user);
            model.addAttribute("medicines", medicineRepository.findAllActive());
            model.addAttribute("testTypes", testTypeRepository.findAll());
            model.addAttribute("appointmentId", request.getAppointmentId());
            model.addAttribute("appointmentInfo",
                    doctorService.getAppointmentForExamination(request.getAppointmentId(), user.getUserId()));
            return "doctor/examine";
        }

        try {
            User user = getSessionUser(session);
            MedicalRecordResponse response =
                    doctorService.saveMedicalRecord(request, user.getUserId());
            redirectAttributes.addFlashAttribute("success",
                    "Lưu hồ sơ khám thành công!");
            return "redirect:/doctor/dashboard";
        } catch (RuntimeException e) {
            User user = getSessionUser(session);
            model.addAttribute("user", user);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("medicines", medicineRepository.findAllActive());
            model.addAttribute("testTypes", testTypeRepository.findAll());
            model.addAttribute("appointmentId", request.getAppointmentId());
            model.addAttribute("appointmentInfo",
                    doctorService.getAppointmentForExamination(request.getAppointmentId(), user.getUserId()));
            return "doctor/examine";
        }
    }

    @PostMapping("/prescriptions/dispense/{id}")
    public String dispensePrescription(@PathVariable Long id,
                                       RedirectAttributes redirectAttributes) {
        try {
            adminService.dispensePrescription(id);
            redirectAttributes.addFlashAttribute("success",
                    "Cấp phát thuốc thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/dashboard";
    }
}
