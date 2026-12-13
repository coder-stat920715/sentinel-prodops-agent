package com.prodops.sentinel.repository;

import com.prodops.sentinel.domain.enums.IncidentStatus;
import com.prodops.sentinel.entity.IncidentEntity;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<IncidentEntity, String> {
    List<IncidentEntity> findByStatus(IncidentStatus status);
}
