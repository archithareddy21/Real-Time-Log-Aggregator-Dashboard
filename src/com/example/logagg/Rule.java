package com.example.logagg;

import java.util.regex.Pattern;

/**
 * A single alerting rule: matches lines via regex.
 */
public class Rule {
    private final String name;
    private final Pattern pattern;

    /**
     * @param name    human-readable rule name
     * @param regex   Java regex to match against each log line
     */
    public Rule(String name, String regex) {
        this.name = name;
        this.pattern = Pattern.compile(regex);
    }

    /** @return true if this rule matches the given line */
    public boolean matches(String line) {
        return pattern.matcher(line).find();
    }

    public String getName() {
        return name;
    }
}
