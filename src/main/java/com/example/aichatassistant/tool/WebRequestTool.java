package com.example.aichatassistant.tool;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class WebRequestTool {

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build();

    @Tool("发送GET请求获取网页内容")
    public String get(String url) {
        log.info("Sending GET request to: {}", url);
        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return "请求失败，状态码: " + response.code();
            }
            String body = response.body() != null ? response.body().string() : "";
            log.info("GET request successful, content length: {}", body.length());
            if (body.length() > 5000) {
                body = body.substring(0, 5000) + "\n...（内容被截断）";
            }
            return body;
        } catch (IOException e) {
            log.error("Error sending GET request: {}", e.getMessage());
            return "请求失败: " + e.getMessage();
        }
    }

    @Tool("获取网页状态码")
    public String getStatusCode(String url) {
        log.info("Getting status code for: {}", url);
        Request request = new Request.Builder()
                .url(url)
                .head()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return "状态码: " + response.code();
        } catch (IOException e) {
            log.error("Error getting status code: {}", e.getMessage());
            return "获取状态码失败: " + e.getMessage();
        }
    }
}