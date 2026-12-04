package com.example.exam.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class MinioConfig {

    @Value("${app.minio.endpoint}")
    private String endpoint;
    @Value("${app.minio.access-key}")
    private String accessKey;
    @Value("${app.minio.secret-key}")
    private String secretKey;
    @Value("${app.minio.bucket}")
    private String bucket;

    @Bean
    public MinioClient minioClient() {
        // 凭据为空时仍可构建客户端（本地未部署 MinIO 时不影响其余模块启动）
        if (!StringUtils.hasText(accessKey) || !StringUtils.hasText(secretKey)) {
            return MinioClient.builder().endpoint(endpoint).credentials("localdev", "localdev123").build();
        }
        return MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
    }

    public String getBucket() {
        return bucket;
    }
}
