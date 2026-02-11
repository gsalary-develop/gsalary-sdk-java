package com.gsalary.sdk.http;

import java.io.IOException;

public interface GSalaryHttpClient extends AutoCloseable {
    GSalaryHttpResponse execute(GSalaryHttpRequest request) throws IOException;

    @Override
    default void close() throws Exception {
        // default no-op
    }
}
