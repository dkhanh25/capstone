package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.ActionRevision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionRevisionRepository extends JpaRepository<ActionRevision, UUID> {
}
