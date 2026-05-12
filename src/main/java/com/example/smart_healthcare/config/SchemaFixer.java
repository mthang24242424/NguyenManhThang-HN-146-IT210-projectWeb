package com.example.smart_healthcare.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(0)
public class SchemaFixer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        dropAppointmentUniqueIndexIfPresent();
    }

    private void dropAppointmentUniqueIndexIfPresent() {
        try {
            jdbcTemplate.execute("ALTER TABLE appointments DROP INDEX uk_doctor_appointment_time");
            log.info("Dropped old unique appointment slot index to allow cancelled slots to be reused");
        } catch (Exception e) {
            log.debug("Old unique appointment slot index does not need to be dropped");
        }
    }
}
