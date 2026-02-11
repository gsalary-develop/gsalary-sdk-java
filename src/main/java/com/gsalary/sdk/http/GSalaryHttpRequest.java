package com.gsalary.sdk.http;

import java.util.HashMap;
import java.util.Map;

public class GSalaryHttpRequest {
    private final String url;
    private final String method;
    private final Map<String, String> headers;
    private String body;

    public GSalaryHttpRequest(String url, String method) {
        this(url, method, new HashMap<>(), null);
    }

    public GSalaryHttpRequest(String url, String method, Map<String, String> headers, String body) {
        this.url = url;
        this.method = method;
        this.headers = headers;
        this.body = body;
    }

    public String getUrl() {
        return url;
    }

    public String getMethod() {
        return method;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void addHeader(String name, String value) {
        this.headers.put(name, value);
    }
}
