package com.goatedairlines.v2.integration;

import com.goatedairlines.v2.GoatedAirlinesV2Application;
import com.goatedairlines.v2.repository.AirportRepository;
import com.goatedairlines.v2.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the full Spring context wires up and Flyway migrates cleanly
 * against H2 (see src/test/resources/application-test.yml) - the closest
 * thing to v2.0's spec's "start the application, verify it starts
 * successfully" check that runs as part of the ordinary test suite rather
 * than requiring a live MySQL instance.
 *
 * <p>Run with {@code mvn test}. A real end-to-end smoke test against MySQL
 * is documented in PROJECT_HANDOVER_CHAT1.md.</p>
 */
@SpringBootTest(classes = GoatedAirlinesV2Application.class)
@ActiveProfiles("test")
class ApplicationContextIntegrationTest {

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Test
    void contextLoads() {
        // If the context fails to start (bad bean wiring, Hibernate schema
        // mismatch against the Flyway-migrated schema, etc.) this test
        // fails before the assertions below even run.
    }

    @Test
    void flywaySeedDataIsPresent() {
        assertThat(airportRepository.findAll()).hasSize(5);
        assertThat(flightRepository.findAll()).hasSize(10);
    }

    @Test
    void seedDataIncludesKnownRoute() {
        assertThat(airportRepository.findByAirportCode("DEL")).isPresent();
        assertThat(airportRepository.findByAirportCode("BOM")).isPresent();
    }

}
