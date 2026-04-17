package com.zixishi.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.zixishi.server.mapper")
@EnableScheduling
public class ZixishiServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZixishiServerApplication.class, args);
    }
}
