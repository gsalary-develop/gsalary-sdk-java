package com.gsalary.sdk.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class DefaultGSalaryHttpClient implements GSalaryHttpClient {

    @Override
    public GSalaryHttpResponse execute(GSalaryHttpRequest request) throws IOException {
        URL url = new URL(request.getUrl());
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(request.getMethod());

        // Set headers
        if (request.getHeaders() != null) {
            for (Map.Entry<String, String> entry : request.getHeaders().entrySet()) {
                connection.setRequestProperty(entry.getKey(), entry.getValue());
            }
        }

        // Set body
        if (request.getBody() != null && !request.getBody().isEmpty()) {
            connection.setDoOutput(true);
            try (OutputStream requestOutput = connection.getOutputStream()) {
                requestOutput.write(request.getBody().getBytes(StandardCharsets.UTF_8));
                requestOutput.flush();
            }
        }

        int responseCode = connection.getResponseCode();
        Map<String, List<String>> responseHeaders = connection.getHeaderFields();
        String responseContent;

        if (responseCode >= HttpURLConnection.HTTP_BAD_REQUEST) {
            responseContent = readErrorResponse(connection);
        } else {
            responseContent = readResponse(connection);
        }

        return new GSalaryHttpResponse(responseCode, responseHeaders, responseContent);
    }

    private String readResponse(HttpURLConnection connection) throws IOException {
        try (InputStream responseInput = connection.getInputStream();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int readLen;
            while ((readLen = responseInput.read(buffer)) != -1) {
                bos.write(buffer, 0, readLen);
            }
            bos.flush();
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private String readErrorResponse(HttpURLConnection connection) throws IOException {
        try (InputStream responseInput = connection.getErrorStream();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            if (responseInput == null) {
                return "";
            }
            byte[] buffer = new byte[1024];
            int readLen;
            while ((readLen = responseInput.read(buffer)) != -1) {
                bos.write(buffer, 0, readLen);
            }
            bos.flush();
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public void close() throws Exception {
        // HttpURLConnection doesn't need explicit close for the connection object itself
    }
}
