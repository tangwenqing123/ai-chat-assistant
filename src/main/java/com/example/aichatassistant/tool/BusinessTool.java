package com.example.aichatassistant.tool;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Slf4j
@Component
public class BusinessTool {

    @Tool("获取当前时间")
    public String getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        String format = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        log.info("Current time: {}", format);
        return "当前时间: " + format;
    }

    @Tool("生成随机数")
    public String generateRandomNumber(int min, int max) {
        if (min > max) {
            return "错误：最小值不能大于最大值";
        }
        Random random = new Random();
        int result = random.nextInt(max - min + 1) + min;
        log.info("Generated random number: {} (range: {} - {})", result, min, max);
        return "随机数: " + result;
    }

    @Tool("字符串处理：反转字符串")
    public String reverseString(String input) {
        String reversed = new StringBuilder(input).reverse().toString();
        log.info("Reversed string: {}", reversed);
        return reversed;
    }

    @Tool("字符串处理：转换为大写")
    public String toUpperCase(String input) {
        String result = input.toUpperCase();
        log.info("Uppercase string: {}", result);
        return result;
    }

    @Tool("字符串处理：转换为小写")
    public String toLowerCase(String input) {
        String result = input.toLowerCase();
        log.info("Lowercase string: {}", result);
        return result;
    }

    @Tool("计算字符串长度")
    public String stringLength(String input) {
        int length = input.length();
        log.info("String length: {}", length);
        return "字符串长度: " + length;
    }
}