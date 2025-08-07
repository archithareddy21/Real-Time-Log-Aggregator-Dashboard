package com.example.logagg;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds all rules and evaluates each log line.
 */
public class RuleEngine {
    private final List<Rule> rules = new ArrayList<>();

    /** Add a rule to be evaluated on each line. */
    public void addRule(Rule rule) {
        rules.add(rule);
    }

    /**
     * Returns the names of all rules that matched this line.
     */
    public List<String> evaluate(String line) {
        List<String> fired = new ArrayList<>();
        for (Rule r : rules) {
            if (r.matches(line)) {
                fired.add(r.getName());
            }
        }
        return fired;
    }
}
