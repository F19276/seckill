package com.seckill.product;

import com.seckill.product.stream.SeckillSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.stream.annotation.EnableBinding;

@SpringBootApplication
@EnableDiscoveryClient
@EnableBinding(SeckillSource.class)
public class SeckillProductApplication {

    public static void main(String[] args) {
        System.setProperty("spring.cloud.nacos.config.import-check.enabled", "false");
        SpringApplication.run(SeckillProductApplication.class, args);
    }
}
