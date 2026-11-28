package com.twistflow.backend.repository;

import com.twistflow.backend.model.QcRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QcRecordRepository extends JpaRepository<QcRecord, String> {
}