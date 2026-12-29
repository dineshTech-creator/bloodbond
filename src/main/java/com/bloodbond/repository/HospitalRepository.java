package com.bloodbond.repository;

import com.bloodbond.entity.Hospital;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    List<Hospital> findAllByOrderByHospitalNameAsc();
}
