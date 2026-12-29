package com.bloodbond.dto;

/** A donor response waiting for admin approval. */
public class PendingApprovalRow {

    private final Long requestId;
    private final Long donorId;
    private final String donorEmail;
    private final String patientName;
    private final String bloodGroup;
    private final String hospitalName;
    private final String status;

    public PendingApprovalRow(Long requestId, Long donorId, String donorEmail, String patientName,
                              String bloodGroup, String hospitalName, String status) {
        this.requestId = requestId;
        this.donorId = donorId;
        this.donorEmail = donorEmail;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospitalName = hospitalName;
        this.status = status;
    }

    public Long getRequestId() {
        return requestId;
    }

    public Long getDonorId() {
        return donorId;
    }

    public String getDonorEmail() {
        return donorEmail;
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

    public String getStatus() {
        return status;
    }
}
