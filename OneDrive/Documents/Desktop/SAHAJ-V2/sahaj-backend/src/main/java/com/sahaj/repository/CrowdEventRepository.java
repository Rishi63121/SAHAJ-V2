package com.sahaj.repository;

import com.sahaj.model.CrowdEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrowdEventRepository extends JpaRepository<CrowdEvent, Long> {

    List<CrowdEvent> findByIsActiveTrue();

    List<CrowdEvent> findByJunctionIdAndIsActiveTrue(String junctionId);
}
