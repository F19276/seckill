package com.seckill.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableAspectJAutoProxy
public class SeckillOrderApplication {

    public static void main(String[] args) {
        System.setProperty("spring.cloud.nacos.config.import-check.enabled", "false");
        SpringApplication.run(SeckillOrderApplication.class, args);
    }
}
