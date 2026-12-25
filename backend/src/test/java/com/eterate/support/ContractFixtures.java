package com.eterate.support;

import java.nio.file.Path;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class ContractFixtures {

    private static final Path CONTRACTS = Path.of("..", "contracts");

    private ContractFixtures() {
    }

    public static JsonNode read(String contract) {
        return new JsonMapper().readTree(CONTRACTS.resolve(contract).resolve("fixture.json").toFile());
    }
}
