package com.activaapp.recordatorio.repository;

import com.activaapp.recordatorio.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {

    List<PushSubscription> findByUsuarioIdAndActivaTrue(Long usuarioId);

    Optional<PushSubscription> findByEndpoint(String endpoint);

    Optional<PushSubscription> findByIdAndUsuarioId(Long id, Long usuarioId);
}
