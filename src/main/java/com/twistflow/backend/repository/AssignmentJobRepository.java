package com.twistflow.backend.repository;

import com.twistflow.backend.model.AssignmentJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssignmentJobRepository extends JpaRepository<AssignmentJob, String> {
}