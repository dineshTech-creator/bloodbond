package com.bloodbond.repository;

import com.bloodbond.entity.Donor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    Optional<Donor> findByEmailAndPassword(String email, String password);

    Optional<Donor> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Donor> findAllByOrderByIdAsc();
}
