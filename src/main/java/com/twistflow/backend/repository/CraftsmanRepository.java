package com.twistflow.backend.repository;

import com.twistflow.backend.model.Craftsman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CraftsmanRepository extends JpaRepository<Craftsman, String> {
}