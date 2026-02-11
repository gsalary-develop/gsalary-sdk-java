package com.gsalary.sdk;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gsalary.sdk.entity.ErrorInfo;
import com.gsalary.sdk.entity.RawGSalaryRequest;
import com.gsalary.sdk.entity.SignatureHeader;
import com.gsalary.sdk.exceptions.GSalaryConnectionException;
import com.gsalary.sdk.exceptions.GSalaryServiceException;
import com.gsalary.sdk.exceptions.GSalarySignatureException;
import com.gsalary.sdk.http.DefaultGSalaryHttpClient;
import com.gsalary.sdk.http.GSalaryHttpClient;
import com.gsalary.sdk.http.GSalaryHttpRequest;
import com.gsalary.sdk.http.GSalaryHttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class GSalaryClient {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final GSalaryConnectionConfig connConfig;
    private final GSalarySignatureHelper signatureHelper;
    private final ObjectMapper objectMapper;
    private final GSalaryHttpClient httpClient;

    public GSalaryClient(GSalaryConnectionConfig connConfig) {
        this.connConfig = connConfig;
        this.signatureHelper = new GSalarySignatureHelper(connConfig);
        this.objectMapper = createObjectMapper();
        this.httpClient = connConfig.getHttpClient() != null ? connConfig.getHttpClient() : new DefaultGSalaryHttpClient();
    }

    private static ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        objectMapper.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }

    public String request(RawGSalaryRequest request) {
        SignatureHeader signatureHeader = signatureHelper.sign(request);
        String requestUrl = connConfig.getEndpoint() + request.concatPath();

        GSalaryHttpRequest httpRequest = new GSalaryHttpRequest(requestUrl, request.getHttpMethod().name());
        httpRequest.addHeader("Authorization", signatureHeader.headerValue());
        httpRequest.addHeader("x-appid", connConfig.getAppid());
        httpRequest.addHeader("Accept", "application/json");

        if (request.hasRequestBody()) {
            httpRequest.addHeader("Content-Type", "application/json");
            httpRequest.setBody(request.getRequestBody());
        }

        try {
            GSalaryHttpResponse response = httpClient.execute(httpRequest);
            int responseCode = response.getStatusCode();
            String responseContent = response.getBody();
            String authorization = response.getFirstHeader("Authorization");

            if (logger.isDebugEnabled()) {
                logger.debug("Request URL: {},  Response status: {}; content: {}", requestUrl, responseCode, responseContent);
            }

            if (responseCode >= 400) {
                ErrorInfo errorInfo = objectMapper.readValue(responseContent, ErrorInfo.class);
                throw new GSalaryServiceException(responseCode, errorInfo.getBizResult(), errorInfo.getErrorCode(), errorInfo.getMessage());
            }

            if (!signatureHelper.verify(request.getHttpMethod().name(), request.concatPath(), responseContent, authorization)) {
                throw new GSalarySignatureException("Failed to verify response signature");
            }
            return responseContent;
        } catch (IOException e) {
            throw new GSalaryConnectionException("Connection to gsalary failed", e);
        }
    }
}
