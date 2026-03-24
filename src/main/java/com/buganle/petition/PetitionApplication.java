package com.buganle.petition;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.buganle.petition.mapper") // 扫描Mapper接口
public class PetitionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetitionApplication.class, args);
    }

}
