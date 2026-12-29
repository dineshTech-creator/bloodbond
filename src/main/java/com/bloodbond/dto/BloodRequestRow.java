package com.bloodbond.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A blood request as shown to donors and receivers. */
public class BloodRequestRow {

    private final Long id;
    private final String patientName;
    private final String bloodGroup;
    private final String hospitalName;
    private final String hospitalCity;
    private final String hospitalAddress;
    private final Double hospitalLatitude;
    private final Double hospitalLongitude;
    private final String status;
    private final LocalDateTime createdAt;
    private final Long assignedDonorId;
    private final String assignedDonorName;
    private Double distanceKm;
    private boolean alreadyResponded;

    public BloodRequestRow(Long id, String patientName, String bloodGroup,
                           String hospitalName, String hospitalCity, String hospitalAddress,
                           Double hospitalLatitude, Double hospitalLongitude,
                           String status, LocalDateTime createdAt,
                           Long assignedDonorId, String assignedDonorName) {
        this.id = id;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospitalName = hospitalName;
        this.hospitalCity = hospitalCity;
        this.hospitalAddress = hospitalAddress;
        this.hospitalLatitude = hospitalLatitude;
        this.hospitalLongitude = hospitalLongitude;
        this.status = status;
        this.createdAt = createdAt;
        this.assignedDonorId = assignedDonorId;
        this.assignedDonorName = assignedDonorName;
    }

    public Long getId() {
        return id;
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

    public String getHospitalAddress() {
        return hospitalAddress;
    }

    public Double getHospitalLatitude() {
        return hospitalLatitude;
    }

    public Double getHospitalLongitude() {
        return hospitalLongitude;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getAssignedDonorId() {
        return assignedDonorId;
    }

    public String getAssignedDonorName() {
        return assignedDonorName;
    }

    public boolean isTrackable() {
        return assignedDonorId != null
                && ("ADMIN_APPROVED".equals(status) || "EMAIL_SENT".equals(status));
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public boolean isAlreadyResponded() {
        return alreadyResponded;
    }

    public void setAlreadyResponded(boolean alreadyResponded) {
        this.alreadyResponded = alreadyResponded;
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? ""
                : createdAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
}
