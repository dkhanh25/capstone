package com.eterate.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import static org.assertj.core.api.Assertions.assertThat;

public final class ContractSchemas {

    private static final String PREFIX = "https://eterate.test/";
    private static final Path CONTRACTS = Path.of("..", "contracts");
    private static final SchemaRegistry REGISTRY = SchemaRegistry.withDefaultDialect(
            SpecificationVersion.DRAFT_2020_12, builder -> builder.schemas(ContractSchemas::load));

    private ContractSchemas() {
    }

    public static void assertMatches(String contract, String schema, String json) {
        SchemaLocation location = SchemaLocation.of(PREFIX + contract + "/openapi.yaml#/components/schemas/" + schema);
        assertThat(REGISTRY.getSchema(location).validate(json, InputFormat.JSON)).as("%s#%s", contract, schema).isEmpty();
    }

    private static String load(String iri) {
        if (!iri.startsWith(PREFIX)) {
            return null;
        }
        try {
            return Files.readString(CONTRACTS.resolve(iri.substring(PREFIX.length())));
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
