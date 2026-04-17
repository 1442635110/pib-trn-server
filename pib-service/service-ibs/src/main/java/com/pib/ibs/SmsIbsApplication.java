package com.pib.ibs;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.pib.**", "com.pib.ibs.**"})
@EnableKnife4j
@MapperScan("com.sms.**.mapper")
public class SmsIbsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmsIbsApplication.class, args);
    }
}
