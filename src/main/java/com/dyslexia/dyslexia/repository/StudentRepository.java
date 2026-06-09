package com.dyslexia.dyslexia.repository;

import com.dyslexia.dyslexia.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
  List<Student> findByGuardianId(Long guardianId);

    List<Student> findAllByClientIdOrderByIdAsc(String clientId);

    default Optional<Student> findByClientId(String clientId) {
        return findAllByClientIdOrderByIdAsc(clientId).stream().findFirst();
    }

    Optional<Student> findFirstByClientId(String id);

    boolean existsByClientId(String clientId);
}
