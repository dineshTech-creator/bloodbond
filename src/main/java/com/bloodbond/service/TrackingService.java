package com.bloodbond.service;

import com.bloodbond.dto.TrackingInfo;
import com.bloodbond.entity.BloodRequest;
import com.bloodbond.entity.Donor;
import com.bloodbond.entity.DonorResponse;
import com.bloodbond.entity.Hospital;
import com.bloodbond.repository.BloodRequestRepository;
import com.bloodbond.repository.DonorResponseRepository;
import com.bloodbond.util.GeoUtil;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackingService {

    private final BloodRequestRepository bloodRequestRepository;
    private final DonorResponseRepository donorResponseRepository;

    public TrackingService(BloodRequestRepository bloodRequestRepository,
                           DonorResponseRepository donorResponseRepository) {
        this.bloodRequestRepository = bloodRequestRepository;
        this.donorResponseRepository = donorResponseRepository;
    }

    /** Returns live tracking info for an approved blood request, or throws if missing. */
    @Transactional(readOnly = true)
    public TrackingInfo getTrackingInfo(Long requestId) {
        BloodRequest request = bloodRequestRepository.findDetailedById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Blood request not found."));

        Hospital hospital = request.getHospital();
        Donor donor = request.getDonor();

        TrackingInfo info = new TrackingInfo();
        info.setRequestId(request.getId());
        info.setPatientName(request.getPatient().getPatientName());
        info.setBloodGroup(request.getBloodGroup());
        info.setRequestStatus(request.getStatus());
        info.setHospitalName(hospital.getHospitalName());
        info.setHospitalCity(hospital.getCity());
        info.setHospitalAddress(hospital.getAddress());
        info.setHospitalLatitude(hospital.getLatitude());
        info.setHospitalLongitude(hospital.getLongitude());

        boolean approved = donor != null
                && (BloodRequest.STATUS_ADMIN_APPROVED.equals(request.getStatus())
                || BloodRequest.STATUS_EMAIL_SENT.equals(request.getStatus()));
        info.setApproved(approved);

        if (approved) {
            info.setDonorName(donor.getName());
            info.setDonorMobile(donor.getMobile());
            info.setDonorEmail(donor.getEmail());

            Optional<DonorResponse> responseOpt = donorResponseRepository
                    .findFirstByRequestIdAndDonorIdAndStatus(requestId, donor.getId(), DonorResponse.STATUS_APPROVED);
            if (responseOpt.isPresent()) {
                DonorResponse dr = responseOpt.get();
                info.setDonorLatitude(dr.getDonorLatitude());
                info.setDonorLongitude(dr.getDonorLongitude());
                info.setTrackingActive(dr.isTrackingActive());
                info.setUpdatedAt(dr.getLocationUpdatedAt());
                info.setDistanceKm(GeoUtil.distanceKm(
                        dr.getDonorLatitude(), dr.getDonorLongitude(),
                        hospital.getLatitude(), hospital.getLongitude()));
            }
        }
        return info;
    }

    @Transactional(readOnly = true)
    public boolean canView(Long requestId, Long donorId, Long receiverId, Long hospitalId,
                           boolean isAdmin, String token) {
        if (isAdmin) {
            return true;
        }
        BloodRequest request = bloodRequestRepository.findDetailedById(requestId).orElse(null);
        if (request == null) {
            return false;
        }
        if (token != null && !token.trim().isEmpty()
                && request.getTrackingToken() != null
                && request.getTrackingToken().equals(token.trim())) {
            return true;
        }
        if (receiverId != null && request.getReceiver().getId().equals(receiverId)) {
            return true;
        }
        if (hospitalId != null && request.getHospital().getId().equals(hospitalId)) {
            return true;
        }
        if (donorId != null && request.getDonor() != null && request.getDonor().getId().equals(donorId)) {
            return true;
        }
        return false;
    }

    /** Updates the approved donor's live GPS coordinates for a request. */
    @Transactional
    public TrackingInfo updateDonorLocation(Long requestId, Long donorId, Double latitude, Double longitude) {
        if (!GeoUtil.isValidCoordinate(latitude, longitude)) {
            throw new IllegalArgumentException("Invalid latitude or longitude.");
        }
        BloodRequest request = bloodRequestRepository.findDetailedById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Blood request not found."));

        if (request.getDonor() == null || !request.getDonor().getId().equals(donorId)) {
            throw new SecurityException("You are not the approved donor for this request.");
        }
        if (BloodRequest.STATUS_COMPLETED.equals(request.getStatus())) {
            throw new IllegalStateException("This blood request has been completed. Live tracking is stopped.");
        }
        if (!BloodRequest.STATUS_ADMIN_APPROVED.equals(request.getStatus())
                && !BloodRequest.STATUS_EMAIL_SENT.equals(request.getStatus())) {
            throw new IllegalStateException("Tracking starts only after admin approval.");
        }

        DonorResponse response = donorResponseRepository
                .findFirstByRequestIdAndDonorIdAndStatus(requestId, donorId, DonorResponse.STATUS_APPROVED)
                .orElseThrow(() -> new IllegalStateException("Donor response has not been approved yet."));

        response.setDonorLatitude(latitude);
        response.setDonorLongitude(longitude);
        response.setTrackingActive(true);
        response.setLocationUpdatedAt(LocalDateTime.now());

        // Also refresh the donor's last known profile location.
        request.getDonor().setLatitude(latitude);
        request.getDonor().setLongitude(longitude);

        return getTrackingInfo(requestId);
    }

    /** Stops active location sharing for the approved donor. */
    @Transactional
    public TrackingInfo stopTracking(Long requestId, Long donorId) {
        DonorResponse response = donorResponseRepository
                .findFirstByRequestIdAndDonorIdAndStatus(requestId, donorId, DonorResponse.STATUS_APPROVED)
                .orElseThrow(() -> new SecurityException("You are not the approved donor for this request."));

        response.setTrackingActive(false);
        response.setLocationUpdatedAt(LocalDateTime.now());
        return getTrackingInfo(requestId);
    }
}
