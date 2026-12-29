package com.bloodbond.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Live tracking payload exchanged between backend and Leaflet map view. */
public class TrackingInfo {

    private Long requestId;
    private String patientName;
    private String bloodGroup;
    private String requestStatus;
    private String hospitalName;
    private String hospitalCity;
    private String hospitalAddress;
    private Double hospitalLatitude;
    private Double hospitalLongitude;
    private String donorName;
    private String donorMobile;
    private String donorEmail;
    private Double donorLatitude;
    private Double donorLongitude;
    private boolean trackingActive;
    private boolean approved;
    private Double distanceKm;
    private String updatedAtDisplay;

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getHospitalCity() {
        return hospitalCity;
    }

    public void setHospitalCity(String hospitalCity) {
        this.hospitalCity = hospitalCity;
    }

    public String getHospitalAddress() {
        return hospitalAddress;
    }

    public void setHospitalAddress(String hospitalAddress) {
        this.hospitalAddress = hospitalAddress;
    }

    public Double getHospitalLatitude() {
        return hospitalLatitude;
    }

    public void setHospitalLatitude(Double hospitalLatitude) {
        this.hospitalLatitude = hospitalLatitude;
    }

    public Double getHospitalLongitude() {
        return hospitalLongitude;
    }

    public void setHospitalLongitude(Double hospitalLongitude) {
        this.hospitalLongitude = hospitalLongitude;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorMobile() {
        return donorMobile;
    }

    public void setDonorMobile(String donorMobile) {
        this.donorMobile = donorMobile;
    }

    public String getDonorEmail() {
        return donorEmail;
    }

    public void setDonorEmail(String donorEmail) {
        this.donorEmail = donorEmail;
    }

    public Double getDonorLatitude() {
        return donorLatitude;
    }

    public void setDonorLatitude(Double donorLatitude) {
        this.donorLatitude = donorLatitude;
    }

    public Double getDonorLongitude() {
        return donorLongitude;
    }

    public void setDonorLongitude(Double donorLongitude) {
        this.donorLongitude = donorLongitude;
    }

    public boolean isTrackingActive() {
        return trackingActive;
    }

    public void setTrackingActive(boolean trackingActive) {
        this.trackingActive = trackingActive;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public String getUpdatedAtDisplay() {
        return updatedAtDisplay;
    }

    public void setUpdatedAtDisplay(String updatedAtDisplay) {
        this.updatedAtDisplay = updatedAtDisplay;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAtDisplay = updatedAt == null ? ""
                : updatedAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }
}
