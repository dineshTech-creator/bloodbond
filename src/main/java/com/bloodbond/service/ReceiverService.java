package com.bloodbond.service;

import com.bloodbond.dto.BloodRequestRow;
import com.bloodbond.dto.ReceiverRegistrationForm;
import com.bloodbond.entity.BloodRequest;
import com.bloodbond.entity.DonorResponse;
import com.bloodbond.entity.Hospital;
import com.bloodbond.entity.Patient;
import com.bloodbond.entity.Receiver;
import com.bloodbond.repository.BloodRequestRepository;
import com.bloodbond.repository.DonorResponseRepository;
import com.bloodbond.repository.HospitalRepository;
import com.bloodbond.repository.PatientRepository;
import com.bloodbond.repository.ReceiverRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiverService {

    private final ReceiverRepository receiverRepository;
    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonorResponseRepository donorResponseRepository;

    public ReceiverService(ReceiverRepository receiverRepository,
                           PatientRepository patientRepository,
                           HospitalRepository hospitalRepository,
                           BloodRequestRepository bloodRequestRepository,
                           DonorResponseRepository donorResponseRepository) {
        this.receiverRepository = receiverRepository;
        this.patientRepository = patientRepository;
        this.hospitalRepository = hospitalRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.donorResponseRepository = donorResponseRepository;
    }

    @Transactional
    public Receiver register(ReceiverRegistrationForm form) {
        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase();
        if (receiverRepository.existsByEmail(email)) {
            throw new IllegalStateException("This email is already registered. Please login instead.");
        }

        Hospital hospital = null;
        if (form.getHospitalId() != null) {
            hospital = hospitalRepository.findById(form.getHospitalId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected hospital does not exist"));
        }

        Receiver receiver = new Receiver();
        receiver.setName(form.getName());
        receiver.setEmail(email);
        receiver.setMobile(form.getMobile());
        receiver.setBloodGroup(form.getBloodGroup());
        receiver.setCity(form.getCity());
        receiver.setDob(form.getDob());
        receiver.setAdharNo(form.getAdhar());
        receiver.setPassword(form.getPassword());
        receiver.setGender(form.getGender());
        receiver.setHospital(hospital);

        return receiverRepository.save(receiver);
    }

    @Transactional(readOnly = true)
    public Optional<Receiver> authenticate(String email, String password) {
        if (email == null || password == null) {
            return Optional.empty();
        }
        return receiverRepository.findByEmailAndPassword(email.trim().toLowerCase(), password);
    }

    @Transactional
    public Patient addPatient(Long receiverId, Long hospitalId, String patientName,
                              String bloodGroup, String conditionDetails) {
        if (hospitalId == null) {
            throw new IllegalArgumentException("Please select a hospital for this patient.");
        }
        Receiver receiver = receiverRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalStateException("Receiver not found"));
        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new IllegalArgumentException("Selected hospital does not exist"));

        Patient patient = new Patient();
        patient.setPatientName(patientName);
        patient.setBloodGroup(bloodGroup);
        patient.setConditionDetails(conditionDetails);
        patient.setHospital(hospital);
        patient.setReceiver(receiver);

        return patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public List<Patient> patientsOfReceiver(Long receiverId) {
        return patientRepository.findByReceiverIdWithHospital(receiverId);
    }

    @Transactional
    public BloodRequest createRequest(Long receiverId, Long patientId) {
        Receiver receiver = receiverRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalStateException("Receiver not found"));
        Patient patient = patientRepository.findByIdWithHospital(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Selected patient was not found"));

        if (patient.getHospital() == null) {
            throw new IllegalStateException("This patient is not linked to a hospital.");
        }
        if (patient.getReceiver() != null && !patient.getReceiver().getId().equals(receiverId)) {
            throw new IllegalStateException("You can only raise requests for patients you added.");
        }

        BloodRequest request = new BloodRequest();
        request.setReceiver(receiver);
        request.setPatient(patient);
        request.setHospital(patient.getHospital());
        request.setBloodGroup(patient.getBloodGroup());
        request.setStatus(BloodRequest.STATUS_PENDING);

        return bloodRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<BloodRequestRow> requestsOfReceiver(Long receiverId) {
        return bloodRequestRepository.findRowsByReceiverId(receiverId);
    }

    @Transactional
    public void completeRequest(Long requestId, Long receiverId) {
        BloodRequest request = bloodRequestRepository.findByIdAndReceiverId(requestId, receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found for this receiver"));

        request.setStatus(BloodRequest.STATUS_COMPLETED);

        List<DonorResponse> responses = donorResponseRepository.findByRequestId(requestId);
        for (DonorResponse response : responses) {
            if (response.isTrackingActive()) {
                response.setTrackingActive(Boolean.FALSE);
                response.setLocationUpdatedAt(LocalDateTime.now());
            }
        }
    }

    @Transactional
    public void deleteRequest(Long requestId, Long receiverId) {
        BloodRequest request = bloodRequestRepository.findByIdAndReceiverId(requestId, receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found for this receiver"));
        List<DonorResponse> responses = donorResponseRepository.findByRequestId(requestId);
        if (!responses.isEmpty()) {
            donorResponseRepository.deleteAll(responses);
            donorResponseRepository.flush();
        }
        bloodRequestRepository.delete(request);
    }

    @Transactional
    public void deletePatient(Long patientId, Long receiverId) {
        Patient patient = patientRepository.findByIdWithHospital(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        if (patient.getReceiver() == null || !patient.getReceiver().getId().equals(receiverId)) {
            throw new IllegalStateException("You can only delete your own patients.");
        }
        List<BloodRequest> requests = bloodRequestRepository.findByPatientIdAndReceiverId(patientId, receiverId);
        for (BloodRequest req : requests) {
            if (!BloodRequest.STATUS_COMPLETED.equals(req.getStatus())) {
                throw new IllegalStateException(
                        "Complete or delete active blood requests for this patient before deleting patient details.");
            }
        }
        for (BloodRequest req : requests) {
            List<DonorResponse> responses = donorResponseRepository.findByRequestId(req.getId());
            if (!responses.isEmpty()) {
                donorResponseRepository.deleteAll(responses);
            }
            bloodRequestRepository.delete(req);
        }
        if (!requests.isEmpty()) {
            donorResponseRepository.flush();
            bloodRequestRepository.flush();
        }
        patientRepository.delete(patient);
    }
}
