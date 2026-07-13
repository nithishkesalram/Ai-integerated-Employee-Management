package com.example.employeeai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.util.Arrays;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String allowedOrigins;
    private final String uploadDir;
    private final String productUploadDir;

    public WebConfig(@Value("${app.cors.allowed-origins}") String allowedOrigins,
                     @Value("${app.upload-dir}") String uploadDir,
                     @Value("${app.product-upload-dir}") String productUploadDir) {
        this.allowedOrigins = allowedOrigins;
        this.uploadDir = uploadDir;
        this.productUploadDir = productUploadDir;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(Arrays.stream(allowedOrigins.split(",")).map(String::trim).toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(uploadDir).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/profile-pictures/**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/");

        String productLocation = Path.of(productUploadDir).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/product-images/**")
                .addResourceLocations(productLocation.endsWith("/") ? productLocation : productLocation + "/");
    }
}
