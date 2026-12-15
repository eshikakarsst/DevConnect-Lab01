package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:restart-persistence-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@TestMethodOrder(OrderAnnotation.class)
class PersistenceAcrossRestartTests {

    private static final String PERSISTED_EMAIL = "restart-check@example.com";

    @Autowired
    private DeveloperRepository developerRepository;

    @Test
    @Order(1)
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void savesDataBeforeContextRestart() {
        Developer developer = new Developer();
        developer.setName("Restart Check");
        developer.setEmail(PERSISTED_EMAIL);
        developer.setPhoneNumber("5550000300");
        developer.setBio("Persistence verification");

        developerRepository.saveAndFlush(developer);
    }

    @Test
    @Order(2)
    void readsPreviouslyCommittedDataAfterContextRestart() {
        assertTrue(developerRepository.findByEmail(PERSISTED_EMAIL).isPresent());
    }
}
