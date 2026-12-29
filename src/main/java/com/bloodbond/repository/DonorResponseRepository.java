package com.bloodbond.repository;

import com.bloodbond.dto.DonorDonationRow;
import com.bloodbond.dto.PendingApprovalRow;
import com.bloodbond.entity.DonorResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonorResponseRepository extends JpaRepository<DonorResponse, Long> {

    @Query("select new com.bloodbond.dto.PendingApprovalRow(br.id, d.id, d.email, p.patientName, "
            + "p.bloodGroup, h.hospitalName, dr.status) "
            + "from DonorResponse dr "
            + "join dr.request br "
            + "join dr.donor d "
            + "join br.patient p "
            + "join br.hospital h "
            + "where dr.status = :status "
            + "order by dr.createdAt asc")
    List<PendingApprovalRow> findRowsByStatus(@Param("status") String status);

    @Query("select new com.bloodbond.dto.DonorDonationRow(br.id, p.patientName, br.bloodGroup, "
            + "h.hospitalName, h.city, dr.status, br.status, dr.trackingActive, dr.createdAt) "
            + "from DonorResponse dr "
            + "join dr.request br "
            + "join br.patient p "
            + "join br.hospital h "
            + "where dr.donor.id = :donorId "
            + "order by dr.createdAt desc")
    List<DonorDonationRow> findRowsByDonorId(@Param("donorId") Long donorId);

    @Query("select dr.request.id from DonorResponse dr where dr.donor.id = :donorId")
    List<Long> findRequestIdsByDonorId(@Param("donorId") Long donorId);

    List<DonorResponse> findByRequestIdAndDonorId(Long requestId, Long donorId);

    List<DonorResponse> findByRequestId(Long requestId);

    Optional<DonorResponse> findFirstByRequestIdAndDonorIdAndStatus(Long requestId, Long donorId, String status);

    boolean existsByRequestIdAndDonorId(Long requestId, Long donorId);
}
