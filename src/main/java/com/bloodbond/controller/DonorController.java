package com.bloodbond.controller;

import com.bloodbond.dto.DonorDonationRow;
import com.bloodbond.dto.DonorRegistrationForm;
import com.bloodbond.entity.Donor;
import com.bloodbond.service.DonorService;
import com.bloodbond.util.GeoUtil;
import java.util.Collections;
import java.util.List;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/donor")
public class DonorController {

    private static final double DEFAULT_RADIUS_KM = 25.0;

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new DonorRegistrationForm());
        }
        return "donor/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") DonorRegistrationForm form,
                           RedirectAttributes redirectAttributes) {
        try {
            donorService.register(form);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/donor/register";
        }
        redirectAttributes.addFlashAttribute("success", "Donor registered successfully! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        Long donorId = (Long) session.getAttribute("donorId");
        Donor donor = donorService.findById(donorId).orElse(null);
        model.addAttribute("donor", donor);
        model.addAttribute("donorEmail", session.getAttribute("donorEmail"));
        model.addAttribute("donations", donorService.donationsBy(donorId));
        model.addAttribute("approvedAlerts", donorService.activeApprovedDonations(donorId));
        return "donor/home";
    }

    @PostMapping("/location")
    public String updateLocation(@RequestParam Double latitude,
                                 @RequestParam Double longitude,
                                 @RequestParam(defaultValue = "/donor/needed") String redirect,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long donorId = (Long) session.getAttribute("donorId");
        try {
            donorService.updateLocation(donorId, latitude, longitude);
            redirectAttributes.addFlashAttribute("success",
                    "Location turned ON and updated. You will now see nearby blood requests.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + ("/donor/home".equals(redirect) ? "/donor/home" : "/donor/needed");
    }

    @PostMapping("/location/toggle")
    public String toggleLocation(@RequestParam boolean enabled,
                                 @RequestParam(required = false) Double latitude,
                                 @RequestParam(required = false) Double longitude,
                                 @RequestParam(defaultValue = "/donor/home") String redirect,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long donorId = (Long) session.getAttribute("donorId");
        try {
            donorService.setLocationEnabled(donorId, enabled, latitude, longitude);
            redirectAttributes.addFlashAttribute("success", enabled
                    ? "Location turned ON! You are now matched with nearby requests."
                    : "Location turned OFF. You will not receive nearby requests until you turn it back on.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + ("/donor/needed".equals(redirect) ? "/donor/needed" : "/donor/home");
    }

    @GetMapping("/needed")
    public String needed(@RequestParam(required = false) Double radiusKm,
                         @RequestParam(required = false) String city,
                         @RequestParam(required = false) Double lat,
                         @RequestParam(required = false) Double lon,
                         HttpSession session,
                         Model model) {
        Long donorId = (Long) session.getAttribute("donorId");
        Donor donor = donorService.findById(donorId).orElse(null);
        String bloodGroup = donor != null ? donor.getBloodGroup() : (String) session.getAttribute("donorBloodGroup");

        Double activeLat = lat != null ? lat : (donor != null ? donor.getLatitude() : null);
        Double activeLon = lon != null ? lon : (donor != null ? donor.getLongitude() : null);
        boolean hasValidCoords = GeoUtil.isValidCoordinate(activeLat, activeLon);
        boolean locationReady = donor != null && donor.isLocationEnabled() && hasValidCoords;

        // Default to 25 km nearby filter when donor hasn't picked a custom radius yet.
        Double effectiveRadius = radiusKm != null ? radiusKm : DEFAULT_RADIUS_KM;

        model.addAttribute("donor", donor);
        model.addAttribute("donorEmail", session.getAttribute("donorEmail"));
        model.addAttribute("donorBloodGroup", bloodGroup);
        model.addAttribute("locationReady", locationReady);
        model.addAttribute("radiusKm", effectiveRadius);
        model.addAttribute("city", city == null ? "" : city);
        model.addAttribute("activeLat", activeLat);
        model.addAttribute("activeLon", activeLon);
        model.addAttribute("requests", locationReady
                ? donorService.openRequestsFor(donorId, bloodGroup, activeLat, activeLon,
                        effectiveRadius > 0 ? effectiveRadius : null, city)
                : Collections.emptyList());
        model.addAttribute("approvedAlerts", donorService.activeApprovedDonations(donorId));
        return "donor/needed";
    }

    @GetMapping("/donations")
    public String donations(HttpSession session, Model model) {
        Long donorId = (Long) session.getAttribute("donorId");
        model.addAttribute("donations", donorService.donationsBy(donorId));
        model.addAttribute("approvedAlerts", donorService.activeApprovedDonations(donorId));
        return "donor/donations";
    }

    @GetMapping("/api/approved-alerts")
    @ResponseBody
    public List<DonorDonationRow> approvedAlertsApi(HttpSession session) {
        Long donorId = (Long) session.getAttribute("donorId");
        return donorService.activeApprovedDonations(donorId);
    }

    @PostMapping("/respond")
    public String respond(@RequestParam Long requestId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Long donorId = (Long) session.getAttribute("donorId");
        try {
            donorService.respondToRequest(donorId, requestId);
            redirectAttributes.addFlashAttribute("success",
                    "Thank you! Your offer has been sent for admin approval. Live tracking activates once approved.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/donor/needed";
    }
}
