package com.example.aichatassistant.tool;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Component
public class FileTool {

    @Value("${knowledge-base.path:./data/docs}")
    private String docsPath;

    @Tool("读取文件内容")
    public String readFile(String filePath) {
        log.info("Reading file: {}", filePath);
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                path = Paths.get(docsPath, filePath);
            }
            if (!Files.exists(path)) {
                return "文件不存在: " + filePath;
            }
            String content = Files.readString(path);
            log.info("File read successfully, length: {} characters", content.length());
            return content;
        } catch (IOException e) {
            log.error("Error reading file: {}", e.getMessage());
            return "读取文件失败: " + e.getMessage();
        }
    }

    @Tool("写入内容到文件")
    public String writeFile(String filePath, String content) {
        log.info("Writing to file: {}", filePath);
        try {
            Path path = Paths.get(docsPath, filePath);
            Files.createDirectories(path.getParent());
            Files.writeString(path, content);
            log.info("File written successfully");
            return "文件写入成功: " + filePath;
        } catch (IOException e) {
            log.error("Error writing file: {}", e.getMessage());
            return "写入文件失败: " + e.getMessage();
        }
    }

    @Tool("列出目录中的文件")
    public String listFiles(String directory) {
        log.info("Listing files in directory: {}", directory);
        try {
            Path dirPath = Paths.get(docsPath, directory);
            if (!Files.exists(dirPath)) {
                return "目录不存在: " + directory;
            }
            List<String> files = Files.list(dirPath)
                    .map(path -> path.getFileName().toString())
                    .toList();
            return String.join("\n", files);
        } catch (IOException e) {
            log.error("Error listing files: {}", e.getMessage());
            return "列出文件失败: " + e.getMessage();
        }
    }

    @Tool("检查文件是否存在")
    public String fileExists(String filePath) {
        try {
            Path path = Paths.get(docsPath, filePath);
            boolean exists = Files.exists(path);
            return exists ? "文件存在" : "文件不存在";
        } catch (Exception e) {
            return "检查失败: " + e.getMessage();
        }
    }
}