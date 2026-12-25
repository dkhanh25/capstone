package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.Action;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionRepository extends JpaRepository<Action, UUID> {
}
