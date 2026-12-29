package com.bloodbond.controller;

import com.bloodbond.entity.Donor;
import com.bloodbond.entity.Receiver;
import com.bloodbond.service.DonorService;
import com.bloodbond.service.ReceiverService;
import java.util.Optional;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final DonorService donorService;
    private final ReceiverService receiverService;
    private final String adminUsername;
    private final String adminPassword;

    public AuthController(DonorService donorService,
                          ReceiverService receiverService,
                          @Value("${bloodbond.admin.username}") String adminUsername,
                          @Value("${bloodbond.admin.password}") String adminPassword) {
        this.donorService = donorService;
        this.receiverService = receiverService;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    // ---------------- Donor login ----------------

    @GetMapping("/donor/login")
    public String donorLoginPage(HttpSession session) {
        if (session.getAttribute("donorId") != null) {
            return "redirect:/donor/home";
        }
        return "donor/login";
    }

    @PostMapping("/donor/login")
    public String donorLogin(@RequestParam String email,
                             @RequestParam String password,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Optional<Donor> donor = donorService.authenticate(email, password);
        if (!donor.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password!");
            return "redirect:/donor/login";
        }

        clearOtherRoles(session);
        session.setAttribute("donorId", donor.get().getId());
        session.setAttribute("donorEmail", donor.get().getEmail());
        session.setAttribute("donorBloodGroup", donor.get().getBloodGroup());
        return "redirect:/donor/needed";
    }

    // ---------------- Receiver login ----------------

    @GetMapping("/receiver/login")
    public String receiverLoginPage(HttpSession session) {
        if (session.getAttribute("receiverId") != null) {
            return "redirect:/receiver/home";
        }
        return "receiver/login";
    }

    @PostMapping("/receiver/login")
    public String receiverLogin(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Optional<Receiver> receiver = receiverService.authenticate(email, password);
        if (!receiver.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password!");
            return "redirect:/receiver/login";
        }

        clearOtherRoles(session);
        Receiver loggedIn = receiver.get();
        session.setAttribute("receiverId", loggedIn.getId());
        session.setAttribute("receiverEmail", loggedIn.getEmail());
        session.setAttribute("hospitalId",
                loggedIn.getHospital() == null ? null : loggedIn.getHospital().getId());
        return "redirect:/receiver/home";
    }

    // ---------------- Admin login ----------------

    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session) {
        if (session.getAttribute("adminUser") != null) {
            return "redirect:/admin/home";
        }
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!adminUsername.equals(username) || !adminPassword.equals(password)) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password!");
            return "redirect:/admin/login";
        }

        clearOtherRoles(session);
        session.setAttribute("adminUser", username);
        return "redirect:/admin/home";
    }

    private void clearOtherRoles(HttpSession session) {
        session.removeAttribute("donorId");
        session.removeAttribute("donorEmail");
        session.removeAttribute("donorBloodGroup");
        session.removeAttribute("receiverId");
        session.removeAttribute("receiverEmail");
        session.removeAttribute("hospitalId");
        session.removeAttribute("adminUser");
    }

    // ---------------- Logout ----------------

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
