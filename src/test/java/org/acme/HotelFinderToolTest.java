package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.helpers.hotels.HotelFinderTool;
import org.acme.helpers.hotels.HotelResults;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class HotelFinderToolTest {

    @Inject
    HotelFinderTool hotelFinderTool;

    @Test
    public void shouldGetAllHotels() {
        LocalDate now = LocalDate.now();
        LocalDate twoDays = now.plusDays(2);

        HotelResults hotels = hotelFinderTool.findHotels("Barcelona", now, twoDays);

        assertThat(hotels.hotels()).hasSize(4);

    }

}
