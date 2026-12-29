package com.bloodbond.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A donor's own response history row, including tracking state after approval. */
public class DonorDonationRow {

    private final Long requestId;
    private final String patientName;
    private final String bloodGroup;
    private final String hospitalName;
    private final String hospitalCity;
    private final String responseStatus;
    private final String requestStatus;
    private final Boolean trackingActive;
    private final LocalDateTime createdAt;

    public DonorDonationRow(Long requestId, String patientName, String bloodGroup,
                            String hospitalName, String hospitalCity,
                            String responseStatus, String requestStatus,
                            Boolean trackingActive, LocalDateTime createdAt) {
        this.requestId = requestId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospitalName = hospitalName;
        this.hospitalCity = hospitalCity;
        this.responseStatus = responseStatus;
        this.requestStatus = requestStatus;
        this.trackingActive = trackingActive;
        this.createdAt = createdAt;
    }

    public Long getRequestId() {
        return requestId;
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

    public String getResponseStatus() {
        return responseStatus;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public boolean isApproved() {
        return "APPROVED".equalsIgnoreCase(responseStatus);
    }

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(requestStatus);
    }

    public boolean isActiveApproved() {
        return isApproved() && !isCompleted();
    }

    public boolean isTrackingActive() {
        return Boolean.TRUE.equals(trackingActive);
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? ""
                : createdAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
}
