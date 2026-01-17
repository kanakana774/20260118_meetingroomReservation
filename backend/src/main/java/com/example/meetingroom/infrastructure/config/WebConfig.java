package com.example.meetingroom.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web関連の設定
 * <p>
 * CORS設定などをカスタマイズ。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * CORS設定
     * <p>
     * フロントエンド（React）からのAPIアクセスを許可。
     * 開発環境ではViteのデフォルトポート（5173）を許可。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:5173",  // Vite開発サーバー
                        "http://localhost:3000"   // 他のフロントエンド環境
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
