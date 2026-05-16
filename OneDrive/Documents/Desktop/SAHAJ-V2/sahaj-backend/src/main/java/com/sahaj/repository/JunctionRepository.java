package com.sahaj.repository;

import com.sahaj.model.Junction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JunctionRepository extends JpaRepository<Junction, String> {
}
