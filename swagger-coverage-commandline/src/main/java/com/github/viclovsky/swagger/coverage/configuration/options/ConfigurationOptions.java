package com.github.viclovsky.swagger.coverage.configuration.options;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.regex.Pattern;
import com.github.viclovsky.swagger.coverage.core.model.OperationKey;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

public class ConfigurationOptions {

    private Map<String, RuleConfigurationOptions> rules = new HashMap<>();
    private Map<String, ResultsWriterOptions> writers = new HashMap<>();

    private List<Exclusion> exclusions = new ArrayList<>();

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public List<Exclusion> getExclusions() {
        return exclusions;
    }

    public void setExclusions(List<Exclusion> rules) {
        if (rules == null || rules.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("exclusions requires a list of rule objects");
        }
        exclusions = new ArrayList<>(rules);
    }

    public boolean excludesOperation(OperationKey operation) {
        return exclusions.stream().anyMatch(rule -> rule.excludesOperation(operation));
    }

    public void normalizeLegacyPaths(boolean enabled) {
        RuleConfigurationOptions legacy = rules.remove("paths");
        if (enabled && legacy != null && legacy.getIgnore() != null) {
            for (String path : legacy.getIgnore()) {
                exclusions.add(new Exclusion(null, "\\A" + Pattern.quote(path) + "\\z", null));
            }
        }
    }

    public Map<String, RuleConfigurationOptions> getRules() {
        return rules;
    }

    public ConfigurationOptions setRules(Map<String, RuleConfigurationOptions> rules) {
        this.rules = rules;
        return this;
    }

    public Map<String, ResultsWriterOptions> getWriters() {
        return writers;
    }

    public ConfigurationOptions setWriters(Map<String, ResultsWriterOptions> writers) {
        this.writers = writers;
        return this;
    }

    @Override
    public String toString() {
        return "ConfigurationOptions{" +
                "rules=" + rules.toString() +
                ", writers=" + writers.toString() +
                '}';
    }
}
