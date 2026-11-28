package com.twistflow.backend.repository;

import com.twistflow.backend.model.MaterialLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialLedgerRepository extends JpaRepository<MaterialLedger, String> {
}