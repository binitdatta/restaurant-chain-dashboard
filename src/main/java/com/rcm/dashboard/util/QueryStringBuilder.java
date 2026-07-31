package com.rcm.dashboard.util;

import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds a "&amp;name=value" query-string fragment (excluding the "page" param)
 * from a set of search-screen filter values, so pagination links can carry
 * the active filters forward instead of resetting them.
 */
public final class QueryStringBuilder {

    private final Map<String, Object> params = new LinkedHashMap<>();

    private QueryStringBuilder() {
    }

    public static QueryStringBuilder create() {
        return new QueryStringBuilder();
    }

    public QueryStringBuilder add(String key, Object value) {
        if (value != null && !value.toString().isBlank()) {
            params.put(key, value);
        }
        return this;
    }

    public String build() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            sb.append("&")
              .append(UriUtils.encode(entry.getKey(), StandardCharsets.UTF_8))
              .append("=")
              .append(UriUtils.encode(entry.getValue().toString(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
