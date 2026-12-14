package com.example.navigation3.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 默认只扫描com.example.navigation3.admin以及下面子包可能会导致 其他模块的注解没挂载上去，加个scanBasePackages扩大范围
@SpringBootApplication(scanBasePackages = "com.example.navigation3")
public class Navigation3AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(Navigation3AdminApplication.class, args);
    }

}
