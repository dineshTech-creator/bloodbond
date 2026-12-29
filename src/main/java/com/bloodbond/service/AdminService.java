package com.bloodbond.service;

import com.bloodbond.dto.AdminRequestRow;
import com.bloodbond.dto.PendingApprovalRow;
import com.bloodbond.entity.BloodRequest;
import com.bloodbond.entity.Donor;
import com.bloodbond.entity.DonorResponse;
import com.bloodbond.entity.Hospital;
import com.bloodbond.repository.BloodRequestRepository;
import com.bloodbond.repository.DonorRepository;
import com.bloodbond.repository.DonorResponseRepository;
import com.bloodbond.repository.HospitalRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final HospitalRepository hospitalRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonorResponseRepository donorResponseRepository;
    private final EmailService emailService;
    private final String baseUrl;

    public AdminService(HospitalRepository hospitalRepository,
                        DonorRepository donorRepository,
                        BloodRequestRepository bloodRequestRepository,
                        DonorResponseRepository donorResponseRepository,
                        EmailService emailService,
                        @Value("${bloodbond.base-url:http://localhost:8080}") String baseUrl) {
        this.hospitalRepository = hospitalRepository;
        this.donorRepository = donorRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.donorResponseRepository = donorResponseRepository;
        this.emailService = emailService;
        this.baseUrl = baseUrl == null ? "http://localhost:8080" : baseUrl.replaceAll("/+$", "");
    }

    @Transactional
    public Hospital addHospital(Hospital hospital) {
        hospital.setStatus("ACTIVE");
        return hospitalRepository.save(hospital);
    }

    @Transactional(readOnly = true)
    public List<Hospital> hospitals() {
        return hospitalRepository.findAllByOrderByHospitalNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Donor> donors() {
        return donorRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<AdminRequestRow> requests() {
        return bloodRequestRepository.findAllRows();
    }

    @Transactional(readOnly = true)
    public List<PendingApprovalRow> pendingApprovals() {
        return donorResponseRepository.findRowsByStatus(DonorResponse.STATUS_PENDING);
    }

    /**
     * Approves the selected donor for a request, then notifies the receiver by email
     * and marks the request as EMAIL_SENT.
     */
    @Transactional
    public void approveMapping(Long requestId, Long donorId) {
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Blood request not found"));
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalArgumentException("Donor not found"));

        List<DonorResponse> responses =
                donorResponseRepository.findByRequestIdAndDonorId(requestId, donorId);
        if (responses.isEmpty()) {
            throw new IllegalStateException("The donor has not responded to this request.");
        }
        for (DonorResponse response : responses) {
            response.setStatus(DonorResponse.STATUS_APPROVED);
            response.setTrackingActive(Boolean.TRUE);
            if (donor.getLatitude() != null && donor.getLongitude() != null) {
                response.setDonorLatitude(donor.getLatitude());
                response.setDonorLongitude(donor.getLongitude());
            }
            response.setLocationUpdatedAt(LocalDateTime.now());
        }

        if (request.getTrackingToken() == null || request.getTrackingToken().trim().isEmpty()) {
            request.setTrackingToken(UUID.randomUUID().toString());
        }
        request.setDonor(donor);
        request.setStatus(BloodRequest.STATUS_ADMIN_APPROVED);

        String receiverEmail = request.getReceiver().getEmail();
        String receiverName = request.getReceiver().getName();
        String hospitalName = request.getHospital().getHospitalName();
        String donorName = donor.getName() == null ? "Approved Donor" : donor.getName();
        String donorMobile = donor.getMobile() == null ? "N/A" : donor.getMobile();
        String trackingUrl = baseUrl + "/track/" + request.getId() + "?token=" + request.getTrackingToken();

        String osmUrl = null;
        if (donor.getLatitude() != null && donor.getLongitude() != null) {
            osmUrl = "https://www.openstreetmap.org/?mlat=" + donor.getLatitude()
                    + "&mlon=" + donor.getLongitude()
                    + "#map=15/" + donor.getLatitude() + "/" + donor.getLongitude();
        }

        String subject = "Blood Donor Found - Live Tracking Map Link";
        String plainText = "Dear " + receiverName + ",\n\n"
                + "Good news! A suitable blood donor has been approved for your request and live tracking is now ON.\n\n"
                + "Donor: " + donorName + "\n"
                + "Donor Mobile: " + donorMobile + "\n"
                + "Hospital: " + hospitalName + "\n\n"
                + "Open live tracking map page:\n" + trackingUrl + "\n"
                + (osmUrl != null ? "\nDonor pin on OpenStreetMap:\n" + osmUrl + "\n" : "")
                + "\nOnce the donation is completed, please sign in and click 'Complete / Stop' on your request.\n\n"
                + "Regards,\nBloodBond Team";

        String html = "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:24px;border:1px solid #eee;border-radius:10px;'>"
                + "<h2 style='color:#B30000;margin-top:0;'>Blood Donor Found &amp; Approved</h2>"
                + "<p>Dear <strong>" + escapeHtml(receiverName) + "</strong>,</p>"
                + "<p>Good news! A suitable blood donor has been approved for your request and <strong>live tracking is now ON</strong>.</p>"
                + "<table style='width:100%;border-collapse:collapse;margin:16px 0;'>"
                + "<tr><td style='padding:8px;border:1px solid #eee;color:#666;'>Donor</td><td style='padding:8px;border:1px solid #eee;'><strong>" + escapeHtml(donorName) + "</strong></td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #eee;color:#666;'>Donor Mobile</td><td style='padding:8px;border:1px solid #eee;'>" + escapeHtml(donorMobile) + "</td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #eee;color:#666;'>Hospital</td><td style='padding:8px;border:1px solid #eee;'>" + escapeHtml(hospitalName) + "</td></tr>"
                + "</table>"
                + "<p style='text-align:center;margin:24px 0;'>"
                + "<a href='" + escapeHtml(trackingUrl) + "' style='display:inline-block;background:#B30000;color:#ffffff;padding:12px 24px;border-radius:6px;text-decoration:none;font-weight:bold;'>Open Live Tracking Map</a>"
                + "</p>"
                + (osmUrl != null
                        ? "<p style='text-align:center;font-size:14px;'><a href='" + escapeHtml(osmUrl) + "' style='color:#0d6efd;'>View Donor Pin on OpenStreetMap</a></p>"
                        : "")
                + "<p style='font-size:13px;color:#666;'>Direct link: <a href='" + escapeHtml(trackingUrl) + "'>" + escapeHtml(trackingUrl) + "</a></p>"
                + "<p style='font-size:13px;color:#666;'>Once the donation is completed, sign in to BloodBond and click <strong>Complete / Stop</strong> on your request.</p>"
                + "<p style='margin-bottom:0;'>Regards,<br><strong>BloodBond Team</strong></p>"
                + "</div>";

        emailService.sendHtml(receiverEmail, subject, plainText, html);

        request.setStatus(BloodRequest.STATUS_EMAIL_SENT);
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
