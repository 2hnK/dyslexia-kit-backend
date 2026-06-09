package com.dyslexia.dyslexia.repository;

import com.dyslexia.dyslexia.entity.Guardian;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuardianRepository extends JpaRepository<Guardian, Long> {
  List<Guardian> findAllByClientIdOrderByIdAsc(String clientId);

  default Optional<Guardian> findByClientId(String clientId) {
    return findAllByClientIdOrderByIdAsc(clientId).stream().findFirst();
  }

  Optional<Guardian> findFirstByClientId(String clientId);

    boolean existsByMatchCodeAndIdNot(String matchCode, Long id);
    boolean existsByClientId(String clientId);

  Optional<Guardian> findByMatchCode(String code);
}
