# GSalary SDK for Java

API文档:

- [中文](https://api.gsalary.com/doc/index.html?lang=cn)
- [英文](https://api.gsalary.com/doc/index.html?lang=en)

## 导入

### Maven
```xml
<dependency>
    <groupId>com.gsalary</groupId>
    <artifactId>gsalary-sdk-java</artifactId>
    <version>1.0.1</version>
</dependency>
```

### Gradle

```text
compile 'com.gsalary:gsalary-sdk-java:1.0'
```

## 准备环境

将appid、客户端私钥、服务端公钥、接入域名配置到GSalary Client

接入域名不应该包含路径部分
```java
import com.gsalary.sdk.GSalaryClient;
import com.gsalary.sdk.GSalaryConnectionConfig;

GSalaryConnectionConfig config = new GSalaryConnectionConfig()
        .setAppid("1111")
        .setClientPrivateKeyFromStream(getClass().getClassLoader().getResourceAsStream("test-private.pem"))
        .setServerPublicKeyFromStream(getClass().getClassLoader().getResourceAsStream("test-public.pem"))
        .setEndpoint("https://api-test.gsalary.com");
GSalaryClient client = new GSalaryClient(config);
```

## HTTP 客户端与连接池

默认情况下，SDK 使用 `HttpURLConnection`。为了获得更好的性能和连接池支持，您可以使用 Apache HttpClient 5：

1. 在项目中添加 Apache HttpClient 5 依赖：
```xml
<dependency>
    <groupId>org.apache.httpcomponents.client5</groupId>
    <artifactId>httpclient5</artifactId>
    <version>5.3.1</version>
</dependency>
```

2. 在 `GSalaryConnectionConfig` 中配置使用 `ApacheGSalaryHttpClient`：
```java
import com.gsalary.sdk.http.ApacheGSalaryHttpClient;

GSalaryConnectionConfig config = new GSalaryConnectionConfig()
        // ... 其他配置
        .setHttpClient(new ApacheGSalaryHttpClient());
GSalaryClient client = new GSalaryClient(config);
```

您也可以向 `ApacheGSalaryHttpClient` 提供自定义的 `CloseableHttpClient` 实例：
```java
CloseableHttpClient customClient = HttpClients.custom()
        .setConnectionManager(poolingManager)
        .build();
config.setHttpClient(new ApacheGSalaryHttpClient(customClient));
```

## 请求接口

### POST请求案例

```java
String path = "/v1/exchange/quotes";
Map<String, Object> requestBody = new HashMap<>();
requestBody.put("sell_currency", "USD");
requestBody.put("buy_currency", "CNY");
requestBody.put("sell_amount", 0.1);
RawGSalaryRequest request = RawGSalaryRequest.post(path, null, new ObjectMapper().writeValueAsString(requestBody));
String responseContent = client.request(request);
System.out.println(responseContent);
```

### GET请求案例

```java
String path = "/v1/cards";
Map<String, String> args = new HashMap<>();
args.put("create_start", "2024-02-01T00:00:00+00:00");
args.put("create_end", "2024-05-01T00:00:00+00:00");
args.put("page", "1");
args.put("limit", "20");
RawGSalaryRequest request = RawGSalaryRequest.get(path, args);
String responseContent = client.request(request);
System.out.println(responseContent);
```