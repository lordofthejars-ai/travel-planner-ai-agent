package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.agent.CityIataService;

import org.junit.jupiter.api.Test;

import java.util.List;


import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class CityIataServiceTest {

    @Inject
    CityIataService cityIataService;

    @Test
    public void shouldReturnIataCodes() {

        String iataCodes = cityIataService.getIataCodes(List.of("Barcelona", "Rome"));
        assertThat(iataCodes).contains("BCN").contains("FCO");

    }

}
