package com.bloodbond.controller;

import com.bloodbond.dto.TrackingInfo;
import com.bloodbond.service.TrackingService;
import java.util.Collections;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/track/{requestId}")
    public String trackPage(@PathVariable Long requestId,
                            @RequestParam(required = false) String token,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Long donorId = (Long) session.getAttribute("donorId");
        Long receiverId = (Long) session.getAttribute("receiverId");
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        boolean isAdmin = session.getAttribute("adminUser") != null;
        boolean hasToken = token != null && !token.trim().isEmpty();

        if (!hasToken && donorId == null && receiverId == null && !isAdmin) {
            return "redirect:/login";
        }
        if (!trackingService.canView(requestId, donorId, receiverId, hospitalId, isAdmin, token)) {
            redirectAttributes.addFlashAttribute("error", "You do not have permission to track this request.");
            if (isAdmin) {
                return "redirect:/admin/requests";
            }
            if (receiverId != null) {
                return "redirect:/receiver/status";
            }
            if (donorId != null) {
                return "redirect:/donor/donations";
            }
            return "redirect:/login";
        }

        TrackingInfo info = trackingService.getTrackingInfo(requestId);
        String role = isAdmin ? "ADMIN" : (donorId != null ? "DONOR" : (receiverId != null ? "RECEIVER" : "GUEST"));

        model.addAttribute("tracking", info);
        model.addAttribute("viewerRole", role);
        model.addAttribute("trackingToken", hasToken ? token.trim() : "");
        model.addAttribute("isDonorViewer", donorId != null && info.isApproved());
        return "tracking/live";
    }

    @GetMapping("/api/tracking/{requestId}")
    @ResponseBody
    public ResponseEntity<?> getTrackingJson(@PathVariable Long requestId,
                                             @RequestParam(required = false) String token,
                                             HttpSession session) {
        Long donorId = (Long) session.getAttribute("donorId");
        Long receiverId = (Long) session.getAttribute("receiverId");
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        boolean isAdmin = session.getAttribute("adminUser") != null;
        boolean hasToken = token != null && !token.trim().isEmpty();

        if (!hasToken && donorId == null && receiverId == null && !isAdmin) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Please log in first."));
        }
        if (!trackingService.canView(requestId, donorId, receiverId, hospitalId, isAdmin, token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Collections.singletonMap("error", "Access denied."));
        }
        return ResponseEntity.ok(trackingService.getTrackingInfo(requestId));
    }

    @PostMapping("/api/tracking/{requestId}")
    @ResponseBody
    public ResponseEntity<?> updateDonorLocation(@PathVariable Long requestId,
                                                 @RequestBody Map<String, Double> payload,
                                                 HttpSession session) {
        Long donorId = (Long) session.getAttribute("donorId");
        if (donorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Only logged-in donors can share location."));
        }
        try {
            Double lat = payload.get("latitude");
            Double lon = payload.get("longitude");
            TrackingInfo updated = trackingService.updateDonorLocation(requestId, donorId, lat, lon);
            return ResponseEntity.ok(updated);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Collections.singletonMap("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PostMapping("/api/tracking/{requestId}/stop")
    @ResponseBody
    public ResponseEntity<?> stopTracking(@PathVariable Long requestId, HttpSession session) {
        Long donorId = (Long) session.getAttribute("donorId");
        if (donorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Only logged-in donors can stop location sharing."));
        }
        try {
            TrackingInfo updated = trackingService.stopTracking(requestId, donorId);
            return ResponseEntity.ok(updated);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Collections.singletonMap("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
