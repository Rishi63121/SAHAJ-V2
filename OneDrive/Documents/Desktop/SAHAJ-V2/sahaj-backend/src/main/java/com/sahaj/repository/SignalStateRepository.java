package com.sahaj.repository;

import com.sahaj.model.SignalState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SignalStateRepository extends JpaRepository<SignalState, String> {
}
