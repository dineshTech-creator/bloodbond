package com.bloodbond.repository;

import com.bloodbond.dto.AdminRequestRow;
import com.bloodbond.dto.BloodRequestRow;
import com.bloodbond.entity.BloodRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {

    @Query("select new com.bloodbond.dto.BloodRequestRow(br.id, p.patientName, p.bloodGroup, "
            + "h.hospitalName, h.city, h.address, h.latitude, h.longitude, "
            + "br.status, br.createdAt, d.id, d.name) "
            + "from BloodRequest br "
            + "join br.patient p "
            + "join br.hospital h "
            + "left join br.donor d "
            + "where br.status = :status and br.bloodGroup = :bloodGroup "
            + "order by br.createdAt desc")
    List<BloodRequestRow> findOpenRequestsForBloodGroup(@Param("status") String status,
                                                        @Param("bloodGroup") String bloodGroup);

    @Query("select new com.bloodbond.dto.BloodRequestRow(br.id, p.patientName, br.bloodGroup, "
            + "h.hospitalName, h.city, h.address, h.latitude, h.longitude, "
            + "br.status, br.createdAt, d.id, d.name) "
            + "from BloodRequest br "
            + "join br.patient p "
            + "join br.hospital h "
            + "left join br.donor d "
            + "where br.hospital.id = :hospitalId "
            + "order by br.createdAt desc")
    List<BloodRequestRow> findRowsByHospitalId(@Param("hospitalId") Long hospitalId);

    @Query("select new com.bloodbond.dto.BloodRequestRow(br.id, p.patientName, br.bloodGroup, "
            + "h.hospitalName, h.city, h.address, h.latitude, h.longitude, "
            + "br.status, br.createdAt, d.id, d.name) "
            + "from BloodRequest br "
            + "join br.patient p "
            + "join br.hospital h "
            + "left join br.donor d "
            + "where br.receiver.id = :receiverId "
            + "order by br.createdAt desc")
    List<BloodRequestRow> findRowsByReceiverId(@Param("receiverId") Long receiverId);

    @Query("select new com.bloodbond.dto.AdminRequestRow(br.id, r.name, r.email, p.patientName, "
            + "br.bloodGroup, h.hospitalName, h.city, d.name, br.status, br.createdAt) "
            + "from BloodRequest br "
            + "join br.receiver r "
            + "join br.patient p "
            + "join br.hospital h "
            + "left join br.donor d "
            + "order by br.createdAt desc")
    List<AdminRequestRow> findAllRows();

    Optional<BloodRequest> findByIdAndReceiverId(Long id, Long receiverId);

    List<BloodRequest> findByPatientIdAndReceiverId(Long patientId, Long receiverId);

    @Query("select br from BloodRequest br "
            + "join fetch br.patient "
            + "join fetch br.hospital "
            + "join fetch br.receiver "
            + "left join fetch br.donor "
            + "where br.id = :id")
    Optional<BloodRequest> findDetailedById(@Param("id") Long id);
}
