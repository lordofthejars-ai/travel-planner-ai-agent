package org.acme;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.helpers.hotels.GoogleHotelsSearchService;
import org.acme.helpers.hotels.HotelSearchResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class GoogleHotelsSearchServiceTest {

    @RestClient
    GoogleHotelsSearchService googleHotelsSearchService;

    @ConfigProperty(name = "serpapi-key", defaultValue = "11111111")
    String serpapiKey;

    @Inject
    ObjectMapper objectMapper;

    @Test
    public void shouldReturnHotels() throws IOException {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate twoDays = tomorrow.plusDays(2);
        HotelSearchResponse hotels = googleHotelsSearchService.findHotel("Barcelona", tomorrow, twoDays, serpapiKey);

        assertThat(hotels.properties()).hasSizeGreaterThan(1);

        objectMapper.writeValue(new File("hotels_rome.json"), hotels);

    }

}
