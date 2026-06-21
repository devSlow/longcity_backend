package com.longcheng.langxi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class LongchengLangxiApplication {
    public static void main(String[] args) {
        SpringApplication.run(LongchengLangxiApplication.class, args);
    }
}
