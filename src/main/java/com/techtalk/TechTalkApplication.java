package com.techtalk;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.techtalk.mapper")
public class TechTalkApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechTalkApplication.class, args);
    }
}
