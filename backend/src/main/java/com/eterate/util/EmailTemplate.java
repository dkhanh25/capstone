package com.eterate.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.util.HtmlUtils;

public final class EmailTemplate {

    private final String text;
    private final String html;

    public EmailTemplate(String name) {
        this.text = read(name + ".txt");
        this.html = read(name + ".html");
    }

    public String text(Map<String, String> values) {
        return fill(text, values, UnaryOperator.identity());
    }

    public String html(Map<String, String> values) {
        return fill(html, values, HtmlUtils::htmlEscape);
    }

    private static String fill(String template, Map<String, String> values, UnaryOperator<String> escape) {
        String filled = template;
        for (Map.Entry<String, String> value : values.entrySet()) {
            filled = filled.replace("{{" + value.getKey() + "}}", escape.apply(value.getValue()));
        }
        return filled;
    }

    private static String read(String file) {
        try {
            return new ClassPathResource("email/" + file).getContentAsString(StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
