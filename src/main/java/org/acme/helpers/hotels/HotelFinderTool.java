package org.acme.helpers.hotels;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.helpers.flights.FlightFinderTool;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class HotelFinderTool {

    @RestClient
    GoogleHotelsSearchService googleHotelsSearchService;

    @ConfigProperty(name = "quarkus.serpapi.mock", defaultValue = "true")
    boolean mock;

    @ConfigProperty(name = "serpapi-key", defaultValue = "11111111")
    String serpapiKey;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    Logger logger;

    public HotelResults findHotels(String city, LocalDate checkInDate, LocalDate checkOutDate) {

        logger.infof("Finding Hotels for %s from %s to %s",
                city, checkInDate, checkOutDate);

        HotelSearchResponse hotels;

        if (mock) {

            logger.warn("Using Mock data for finding hotels");
            try {
                hotels = objectMapper.readValue(FlightFinderTool.class
                                .getClassLoader()
                                .getResourceAsStream("/hotels_rome.json"),
                        HotelSearchResponse.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            hotels = googleHotelsSearchService.findHotel(city, checkInDate, checkOutDate, serpapiKey);
        }

        List<HotelResults.Hotel> hotelsList = hotels.properties()
                .stream()
                .limit(4)
                .map(p ->
                        new HotelResults.Hotel(p.name(), p.totalRate().extractedLowest(),
                                p.images().getFirst().thumbnail(), p.overallRating(),
                                p.extractedHotelClass(), p.amenities())
                )
                .toList();

        return new HotelResults(hotelsList);

    }

}
