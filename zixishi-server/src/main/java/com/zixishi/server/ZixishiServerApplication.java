package com.zixishi.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {UserDetailsServiceAutoConfiguration.class})
@MapperScan("com.zixishi.server.mapper")
@EnableScheduling
public class ZixishiServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZixishiServerApplication.class, args);
    }
}
