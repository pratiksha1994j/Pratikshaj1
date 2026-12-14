package com.clearledger.labs.day2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The record the classifier must return.
 *
 * <pre>{"category": one of CATEGORIES, "priority": "P1"|"P2"|"P3",
 *  "confidence": 0..1, "rationale": short text}</pre>
 *
 * {@link #validate()} plays the role a schema validator plays in other stacks: call it on
 * every result before you trust it.
 */
public record Classification(
        String category,
        String priority,
        Double confidence,
        String rationale,
        @JsonProperty("needs_review") boolean needsReview) {

    /** Throws IllegalArgumentException when any field breaks the contract. Returns this when valid. */
    public Classification validate() {
        if (category == null || !Common.CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("category not allowed: " + category);
        }
        if (priority == null || !Common.PRIORITIES.contains(priority)) {
            throw new IllegalArgumentException("priority not allowed: " + priority);
        }
        if (confidence == null || confidence < 0 || confidence > 1) {
            throw new IllegalArgumentException("confidence must be between 0 and 1: " + confidence);
        }
        if (rationale == null || rationale.length() > 300) {
            throw new IllegalArgumentException("rationale missing or longer than 300 characters");
        }
        return this;
    }

    public Classification withNeedsReview(boolean flag) {
        return new Classification(category, priority, confidence, rationale, flag);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("category", category);
        m.put("priority", priority);
        m.put("confidence", confidence);
        m.put("rationale", rationale);
        m.put("needs_review", needsReview);
        return m;
    }
}
