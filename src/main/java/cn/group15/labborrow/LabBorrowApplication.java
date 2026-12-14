package cn.group15.labborrow;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("cn.group15.labborrow.mapper")
public class LabBorrowApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabBorrowApplication.class, args);
    }
}
