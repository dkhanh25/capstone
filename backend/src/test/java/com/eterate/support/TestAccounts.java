package com.eterate.support;

import java.util.UUID;

import com.eterate.security.PasswordHasher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class TestAccounts {

    public static final String PASSWORD = "fixture password only";

    private final JdbcClient jdbc;
    private final PasswordHasher passwords;
    private String passwordHash;

    TestAccounts(JdbcClient jdbc, PasswordHasher passwords) {
        this.jdbc = jdbc;
        this.passwords = passwords;
    }

    public static String emailOf(UUID id) {
        return id + "@example.test";
    }

    public synchronized UUID createWithPassword() {
        if (passwordHash == null) {
            passwordHash = passwords.hash(PASSWORD);
        }
        UUID id = create();
        jdbc.sql("update account set password_hash = :hash where id = :id")
                .param("hash", passwordHash).param("id", id).update();
        return id;
    }

    public UUID create() {
        UUID id = UUID.randomUUID();
        jdbc.sql("""
                insert into account (id, email, display_name, password_hash, created_at)
                values (:id, :email, 'Test', 'none', now())""")
                .param("id", id).param("email", emailOf(id)).update();
        return id;
    }
}
