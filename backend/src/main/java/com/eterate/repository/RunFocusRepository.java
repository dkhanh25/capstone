package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.RunFocus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RunFocusRepository extends JpaRepository<RunFocus, UUID> {

    Optional<RunFocus> findByRunId(UUID runId);
}
