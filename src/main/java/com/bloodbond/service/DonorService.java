package com.bloodbond.service;

import com.bloodbond.dto.BloodRequestRow;
import com.bloodbond.dto.DonorDonationRow;
import com.bloodbond.dto.DonorRegistrationForm;
import com.bloodbond.entity.BloodRequest;
import com.bloodbond.entity.Donor;
import com.bloodbond.entity.DonorResponse;
import com.bloodbond.repository.BloodRequestRepository;
import com.bloodbond.repository.DonorRepository;
import com.bloodbond.repository.DonorResponseRepository;
import com.bloodbond.util.GeoUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DonorService {

    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonorResponseRepository donorResponseRepository;

    public DonorService(DonorRepository donorRepository,
                        BloodRequestRepository bloodRequestRepository,
                        DonorResponseRepository donorResponseRepository) {
        this.donorRepository = donorRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.donorResponseRepository = donorResponseRepository;
    }

    @Transactional
    public Donor register(DonorRegistrationForm form) {
        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase();
        if (donorRepository.existsByEmail(email)) {
            throw new IllegalStateException("This email is already registered. Please login instead.");
        }

        Donor donor = new Donor();
        donor.setName(form.getName());
        donor.setEmail(email);
        donor.setMobile(form.getMobile());
        donor.setBloodGroup(form.getBloodGroup());
        donor.setCity(form.getCity());
        if (GeoUtil.isValidCoordinate(form.getLatitude(), form.getLongitude())) {
            donor.setLatitude(form.getLatitude());
            donor.setLongitude(form.getLongitude());
            donor.setLocationEnabled(Boolean.TRUE);
            donor.setLocationUpdatedAt(LocalDateTime.now());
        } else {
            donor.setLocationEnabled(Boolean.FALSE);
        }
        donor.setDob(form.getDob());
        donor.setAdharNo(form.getAdhar());
        donor.setPassword(form.getPassword());
        donor.setGender(form.getGender());

        return donorRepository.save(donor);
    }

    @Transactional(readOnly = true)
    public Optional<Donor> authenticate(String email, String password) {
        if (email == null || password == null) {
            return Optional.empty();
        }
        return donorRepository.findByEmailAndPassword(email.trim().toLowerCase(), password);
    }

    @Transactional(readOnly = true)
    public Optional<Donor> findById(Long donorId) {
        return donorRepository.findById(donorId);
    }

    @Transactional
    public void updateLocation(Long donorId, Double latitude, Double longitude) {
        if (!GeoUtil.isValidCoordinate(latitude, longitude)) {
            throw new IllegalArgumentException("Invalid latitude or longitude.");
        }
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalStateException("Donor not found"));
        donor.setLatitude(latitude);
        donor.setLongitude(longitude);
        donor.setLocationEnabled(Boolean.TRUE);
        donor.setLocationUpdatedAt(LocalDateTime.now());
    }

    @Transactional
    public void setLocationEnabled(Long donorId, boolean enabled, Double latitude, Double longitude) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalStateException("Donor not found"));
        if (enabled) {
            if (GeoUtil.isValidCoordinate(latitude, longitude)) {
                donor.setLatitude(latitude);
                donor.setLongitude(longitude);
            } else if (!GeoUtil.isValidCoordinate(donor.getLatitude(), donor.getLongitude())) {
                throw new IllegalArgumentException("Please allow GPS access or pin your location to turn on availability.");
            }
            donor.setLocationEnabled(Boolean.TRUE);
            donor.setLocationUpdatedAt(LocalDateTime.now());
        } else {
            donor.setLocationEnabled(Boolean.FALSE);
        }
    }

    @Transactional(readOnly = true)
    public List<BloodRequestRow> openRequestsFor(Long donorId, String bloodGroup, Double donorLat,
                                                 Double donorLon, Double maxRadiusKm, String cityFilter) {
        List<BloodRequestRow> rows = bloodRequestRepository
                .findOpenRequestsForBloodGroup(BloodRequest.STATUS_PENDING, bloodGroup);
        Set<Long> respondedRequestIds = donorId == null
                ? new HashSet<>()
                : new HashSet<>(donorResponseRepository.findRequestIdsByDonorId(donorId));

        boolean hasCoords = GeoUtil.isValidCoordinate(donorLat, donorLon);
        String cityQuery = cityFilter == null ? "" : cityFilter.trim().toLowerCase();

        List<BloodRequestRow> filtered = new ArrayList<>();
        for (BloodRequestRow row : rows) {
            row.setAlreadyResponded(respondedRequestIds.contains(row.getId()));
            if (!cityQuery.isEmpty()) {
                String hospitalCity = row.getHospitalCity() == null ? "" : row.getHospitalCity().toLowerCase();
                String hospitalName = row.getHospitalName() == null ? "" : row.getHospitalName().toLowerCase();
                if (!hospitalCity.contains(cityQuery) && !hospitalName.contains(cityQuery)) {
                    continue;
                }
            }
            if (hasCoords) {
                Double km = GeoUtil.distanceKm(donorLat, donorLon,
                        row.getHospitalLatitude(), row.getHospitalLongitude());
                row.setDistanceKm(km);
                if (maxRadiusKm != null && maxRadiusKm > 0 && km != null && km > maxRadiusKm) {
                    continue;
                }
            }
            filtered.add(row);
        }

        if (hasCoords) {
            filtered.sort(Comparator.comparing(BloodRequestRow::getDistanceKm,
                    Comparator.nullsLast(Double::compareTo)));
        }
        return filtered;
    }

    @Transactional(readOnly = true)
    public List<DonorDonationRow> donationsBy(Long donorId) {
        return donorResponseRepository.findRowsByDonorId(donorId);
    }

    @Transactional(readOnly = true)
    public List<DonorDonationRow> activeApprovedDonations(Long donorId) {
        if (donorId == null) {
            return new ArrayList<>();
        }
        List<DonorDonationRow> all = donorResponseRepository.findRowsByDonorId(donorId);
        List<DonorDonationRow> alerts = new ArrayList<>();
        for (DonorDonationRow row : all) {
            if (row.isActiveApproved()) {
                alerts.add(row);
            }
        }
        return alerts;
    }

    @Transactional
    public void respondToRequest(Long donorId, Long requestId) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalStateException("Donor not found"));

        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Blood request not found"));

        if (!BloodRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException("This request is no longer open.");
        }
        if (donorResponseRepository.existsByRequestIdAndDonorId(requestId, donorId)) {
            throw new IllegalStateException("You have already responded to this request.");
        }

        DonorResponse response = new DonorResponse();
        response.setDonor(donor);
        response.setRequest(request);
        response.setReceiver(request.getReceiver());
        response.setHospital(request.getHospital());
        response.setStatus(DonorResponse.STATUS_PENDING);
        donorResponseRepository.save(response);
    }
}
