package com.eterate.support;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class TestAccounts {

    private final JdbcClient jdbc;

    TestAccounts(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public UUID create() {
        UUID id = UUID.randomUUID();
        jdbc.sql("insert into account (id, created_at) values (:id, now())").param("id", id).update();
        return id;
    }
}
