package com.gsalary.sdk.http;

import java.util.List;
import java.util.Map;

public class GSalaryHttpResponse {
    private final int statusCode;
    private final Map<String, List<String>> headers;
    private final String body;

    public GSalaryHttpResponse(int statusCode, Map<String, List<String>> headers, String body) {
        this.statusCode = statusCode;
        this.headers = headers;
        this.body = body;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public Map<String, List<String>> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public String getFirstHeader(String name) {
        if (headers == null) {
            return null;
        }
        List<String> values = headers.get(name);
        if (values == null || values.isEmpty()) {
            // Try case-insensitive
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(name)) {
                    values = entry.getValue();
                    break;
                }
            }
        }
        return (values == null || values.isEmpty()) ? null : values.get(0);
    }
}
