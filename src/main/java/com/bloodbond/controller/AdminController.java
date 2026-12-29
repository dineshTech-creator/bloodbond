package com.bloodbond.controller;

import com.bloodbond.service.AdminService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        model.addAttribute("adminUser", session.getAttribute("adminUser"));
        return "admin/home";
    }

    @GetMapping("/hospitals/new")
    public String addHospitalPage(Model model) {
        model.addAttribute("hospitals", adminService.hospitals());
        return "admin/add-hospital";
    }

    @PostMapping("/hospitals")
    public String addHospital(@RequestParam String hospitalName,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) String address,
                              @RequestParam(required = false) Double latitude,
                              @RequestParam(required = false) Double longitude,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) String contact,
                              RedirectAttributes redirectAttributes) {
        try {
            com.bloodbond.entity.Hospital hospital = new com.bloodbond.entity.Hospital();
            hospital.setHospitalName(hospitalName);
            hospital.setCity(city);
            hospital.setAddress(address);
            hospital.setLatitude(latitude);
            hospital.setLongitude(longitude);
            hospital.setEmail(email);
            hospital.setContact(contact);
            adminService.addHospital(hospital);
            redirectAttributes.addFlashAttribute("success", "Hospital added successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/hospitals/new";
    }

    @GetMapping("/mapping")
    public String mapping(Model model) {
        model.addAttribute("approvals", adminService.pendingApprovals());
        return "admin/mapping";
    }

    @PostMapping("/mapping/approve")
    public String approve(@RequestParam Long requestId,
                          @RequestParam Long donorId,
                          RedirectAttributes redirectAttributes) {
        try {
            adminService.approveMapping(requestId, donorId);
            redirectAttributes.addFlashAttribute("success",
                    "Donor approved and the receiver has been notified.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/mapping";
    }

    @GetMapping("/donors")
    public String donors(Model model) {
        model.addAttribute("donors", adminService.donors());
        return "admin/donors";
    }

    @GetMapping("/requests")
    public String requests(Model model) {
        model.addAttribute("requests", adminService.requests());
        return "admin/requests";
    }
}
