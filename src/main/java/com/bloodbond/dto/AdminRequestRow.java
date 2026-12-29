package com.bloodbond.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A blood request as listed in the admin console. */
public class AdminRequestRow {

    private final Long id;
    private final String receiverName;
    private final String receiverEmail;
    private final String patientName;
    private final String bloodGroup;
    private final String hospitalName;
    private final String hospitalCity;
    private final String donorName;
    private final String status;
    private final LocalDateTime createdAt;

    public AdminRequestRow(Long id, String receiverName, String receiverEmail, String patientName,
                           String bloodGroup, String hospitalName, String hospitalCity,
                           String donorName, String status, LocalDateTime createdAt) {
        this.id = id;
        this.receiverName = receiverName;
        this.receiverEmail = receiverEmail;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospitalName = hospitalName;
        this.hospitalCity = hospitalCity;
        this.donorName = donorName;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getHospitalCity() {
        return hospitalCity;
    }

    public String getDonorName() {
        return donorName;
    }

    public boolean isTrackable() {
        return donorName != null
                && ("ADMIN_APPROVED".equals(status) || "EMAIL_SENT".equals(status));
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? ""
                : createdAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
}
