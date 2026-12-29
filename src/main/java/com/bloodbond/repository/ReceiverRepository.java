package com.bloodbond.repository;

import com.bloodbond.entity.Receiver;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiverRepository extends JpaRepository<Receiver, Long> {

    Optional<Receiver> findByEmailAndPassword(String email, String password);

    Optional<Receiver> findByEmail(String email);

    boolean existsByEmail(String email);
}
