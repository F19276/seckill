package com.seckill.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class SeckillGatewayApplication {

    public static void main(String[] args) {
        System.setProperty("spring.cloud.nacos.config.import-check.enabled", "false");
        SpringApplication.run(SeckillGatewayApplication.class, args);
    }
}
