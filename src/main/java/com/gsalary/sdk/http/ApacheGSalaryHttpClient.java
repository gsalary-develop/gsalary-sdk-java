package com.gsalary.sdk.http;

import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApacheGSalaryHttpClient implements GSalaryHttpClient {

    private final CloseableHttpClient httpClient;
    private final boolean ownClient;

    public ApacheGSalaryHttpClient() {
        this(createDefaultClient(), true);
    }

    public ApacheGSalaryHttpClient(CloseableHttpClient httpClient) {
        this(httpClient, false);
    }

    private ApacheGSalaryHttpClient(CloseableHttpClient httpClient, boolean ownClient) {
        this.httpClient = httpClient;
        this.ownClient = ownClient;
    }

    private static CloseableHttpClient createDefaultClient() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(200);
        connectionManager.setDefaultMaxPerRoute(20);
        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .build();
    }

    @Override
    public GSalaryHttpResponse execute(GSalaryHttpRequest request) throws IOException {
        HttpUriRequestBase httpRequest;
        String method = request.getMethod().toUpperCase();
        switch (method) {
            case "GET":
                httpRequest = new HttpGet(request.getUrl());
                break;
            case "POST":
                httpRequest = new HttpPost(request.getUrl());
                break;
            case "PUT":
                httpRequest = new HttpPut(request.getUrl());
                break;
            case "DELETE":
                httpRequest = new HttpUriRequestBase("DELETE", java.net.URI.create(request.getUrl()));
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        if (request.getHeaders() != null) {
            for (Map.Entry<String, String> entry : request.getHeaders().entrySet()) {
                httpRequest.addHeader(entry.getKey(), entry.getValue());
            }
        }

        if (request.getBody() != null && !request.getBody().isEmpty()) {
            httpRequest.setEntity(new StringEntity(request.getBody(), StandardCharsets.UTF_8));
        }

        return httpClient.execute(httpRequest, response -> {
            int statusCode = response.getCode();
            Map<String, List<String>> responseHeaders = new HashMap<>();
            for (Header header : response.getHeaders()) {
                responseHeaders.computeIfAbsent(header.getName(), k -> new ArrayList<>()).add(header.getValue());
            }
            String body = response.getEntity() != null ? EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8) : "";
            return new GSalaryHttpResponse(statusCode, responseHeaders, body);
        });
    }

    @Override
    public void close() throws Exception {
        if (ownClient && httpClient != null) {
            httpClient.close();
        }
    }
}
