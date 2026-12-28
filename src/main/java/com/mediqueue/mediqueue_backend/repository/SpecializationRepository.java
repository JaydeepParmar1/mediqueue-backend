package com.mediqueue.mediqueue_backend.repository;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mediqueue.mediqueue_backend.entity.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecializationRepository extends JpaRepository<Specialization, Long> {
    boolean existsByNameIgnoreCase(String name);
}
