package com.bloodbond.controller;

import com.bloodbond.dto.ReceiverRegistrationForm;
import com.bloodbond.service.AdminService;
import com.bloodbond.service.ReceiverService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/receiver")
public class ReceiverController {

    private final ReceiverService receiverService;
    private final AdminService adminService;

    public ReceiverController(ReceiverService receiverService, AdminService adminService) {
        this.receiverService = receiverService;
        this.adminService = adminService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ReceiverRegistrationForm());
        }
        return "receiver/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") ReceiverRegistrationForm form,
                           RedirectAttributes redirectAttributes) {
        try {
            receiverService.register(form);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/receiver/register";
        }
        redirectAttributes.addFlashAttribute("success", "Receiver registered successfully! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        model.addAttribute("receiverEmail", session.getAttribute("receiverEmail"));
        model.addAttribute("patientCount", receiverService.patientsOfReceiver(receiverId).size());
        model.addAttribute("requestCount", receiverService.requestsOfReceiver(receiverId).size());
        return "receiver/home";
    }

    @GetMapping("/patients/new")
    public String addPatientPage(HttpSession session, Model model) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        model.addAttribute("hospitals", adminService.hospitals());
        model.addAttribute("patients", receiverService.patientsOfReceiver(receiverId));
        return "receiver/add-patient";
    }

    @PostMapping("/patients")
    public String addPatient(@RequestParam Long hospitalId,
                             @RequestParam String patientName,
                             @RequestParam String bloodGroup,
                             @RequestParam(required = false) String conditionDetails,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        try {
            receiverService.addPatient(receiverId, hospitalId, patientName, bloodGroup, conditionDetails);
            redirectAttributes.addFlashAttribute("success", "Patient added successfully with the selected hospital.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/receiver/patients/new";
    }

    @GetMapping("/request")
    public String requestPage(HttpSession session, Model model) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        model.addAttribute("receiverEmail", session.getAttribute("receiverEmail"));
        model.addAttribute("patients", receiverService.patientsOfReceiver(receiverId));
        return "receiver/request";
    }

    @PostMapping("/request")
    public String sendRequest(@RequestParam(required = false) Long patientId,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (patientId == null) {
            redirectAttributes.addFlashAttribute("error", "Please select a patient.");
            return "redirect:/receiver/request";
        }
        Long receiverId = (Long) session.getAttribute("receiverId");
        try {
            receiverService.createRequest(receiverId, patientId);
            redirectAttributes.addFlashAttribute("success",
                    "Blood request sent to nearby compatible donors.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/receiver/request";
    }

    @GetMapping("/status")
    public String status(HttpSession session, Model model) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        model.addAttribute("receiverEmail", session.getAttribute("receiverEmail"));
        model.addAttribute("requests", receiverService.requestsOfReceiver(receiverId));
        return "receiver/status";
    }

    @PostMapping("/requests/{id}/complete")
    public String completeRequest(@PathVariable Long id,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        try {
            receiverService.completeRequest(id, receiverId);
            redirectAttributes.addFlashAttribute("success",
                    "Request marked as completed and live tracking has been stopped.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "You can only stop your own requests.");
        }
        return "redirect:/receiver/status";
    }

    @PostMapping("/requests/{id}/delete")
    public String deleteRequest(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        try {
            receiverService.deleteRequest(id, receiverId);
            redirectAttributes.addFlashAttribute("success", "Request log deleted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/receiver/status";
    }

    @PostMapping("/patients/{id}/delete")
    public String deletePatient(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long receiverId = (Long) session.getAttribute("receiverId");
        try {
            receiverService.deletePatient(id, receiverId);
            redirectAttributes.addFlashAttribute("success", "Patient details deleted.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/receiver/patients/new";
    }
}
