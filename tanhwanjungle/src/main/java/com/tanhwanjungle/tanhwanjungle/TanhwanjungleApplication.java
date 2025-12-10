package com.tanhwanjungle.tanhwanjungle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ★ 여기에 import 추가
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Autowired;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;

@SpringBootApplication
public class TanhwanjungleApplication {

    public static void main(String[] args) {
        SpringApplication.run(TanhwanjungleApplication.class, args);
    }

    // ★ 여기다가 Bean 추가
    @Bean
    public CommandLineRunner manualFlywayMigrate(@Autowired DataSource ds) {
        return args -> {
            System.out.println(">>> Attempting manual Flyway configure + baselineOnMigrate + migrate...");
            org.flywaydb.core.Flyway f = org.flywaydb.core.Flyway.configure()
                    .dataSource(ds)
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)    // 핵심: 기존 non-empty schema를 baseline으로 처리
                    .baselineVersion("1")       // 선택: baseline 버전 지정 (기본 "1")
                    .load();
            try {
                var result = f.migrate();
                System.out.println(">>> manual Flyway migrate result: " + result);
                System.out.println(">>> After migrate, applied migrations (info): " + f.info().applied().length);
                for (var m : f.info().applied()) {
                    System.out.println("   - " + m.getVersion() + " : " + m.getDescription());
                }
            } catch (Exception e) {
                System.out.println(">>> manual Flyway migrate FAILED: " + e.getMessage());
                e.printStackTrace(System.out);
            }
        };
    }

}


