package com.bloodbond.repository;

import com.bloodbond.entity.Patient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByHospitalIdOrderByPatientNameAsc(Long hospitalId);

    @Query("select p from Patient p join fetch p.hospital where p.receiver.id = :receiverId order by p.patientName asc")
    List<Patient> findByReceiverIdWithHospital(@Param("receiverId") Long receiverId);

    @Query("select p from Patient p join fetch p.hospital left join fetch p.receiver where p.id = :id")
    Optional<Patient> findByIdWithHospital(@Param("id") Long id);
}
