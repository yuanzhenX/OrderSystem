package com.example.board_demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "merchant")
public class MerchantConfig {
    private String name;
    private String address;
    private String contactPhone;
    private String businessHours;
    private String description;
    private String username;
    private String password;
    private String role;

}