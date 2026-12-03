package com.github.viclovsky.swagger.coverage.configuration.options;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.viclovsky.swagger.coverage.core.model.OperationKey;
import io.swagger.v3.oas.models.PathItem.HttpMethod;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class Exclusion {
    private final HttpMethod method;
    private final Pattern path;
    private final Pattern condition;

    @JsonCreator
    public Exclusion(@JsonProperty("method") HttpMethod method,
                            @JsonProperty("path") String path,
                            @JsonProperty("condition") String condition) {
        if (path == null && condition == null) {
            throw new IllegalArgumentException("exclusions entry requires path or condition");
        }
        this.method = method;
        this.path = compile("path", path);
        this.condition = compile("condition", condition);
    }

    private static Pattern compile(String field, String expression) {
        if (expression == null) {
            return null;
        }
        if (expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty exclusions." + field + " regex");
        }
        try {
            return Pattern.compile(expression);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid exclusions." + field + " regex: " + expression, e);
        }
    }

    private boolean inScope(OperationKey operation) {
        return (method == null || method == operation.getHttpMethod())
                && (path == null || path.matcher(operation.getPath()).find());
    }

    public boolean excludesOperation(OperationKey operation) {
        return condition == null && inScope(operation);
    }

    public boolean excludesCondition(OperationKey operation, String name) {
        return condition != null && inScope(operation) && condition.matcher(name).find();
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getPath() {
        return path == null ? null : path.pattern();
    }

    public String getCondition() {
        return condition == null ? null : condition.pattern();
    }
}
