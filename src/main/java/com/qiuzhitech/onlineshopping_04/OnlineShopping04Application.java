package com.qiuzhitech.onlineshopping_04;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.qiuzhitech.onlineshopping_04.db.mappers")
public class OnlineShopping04Application {

    public static void main(String[] args) {
        SpringApplication.run(OnlineShopping04Application.class, args);
    }

}
