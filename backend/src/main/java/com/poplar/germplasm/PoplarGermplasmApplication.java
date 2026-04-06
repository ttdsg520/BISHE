package com.poplar.germplasm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.poplar.germplasm.mapper")
@EnableCaching
public class PoplarGermplasmApplication {

    public static void main(String[] args) {
        SpringApplication.run(PoplarGermplasmApplication.class, args);
    }
}
