package com.example.mybackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.mybackend.mapper")
public class MybackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MybackendApplication.class, args);
    }

}
