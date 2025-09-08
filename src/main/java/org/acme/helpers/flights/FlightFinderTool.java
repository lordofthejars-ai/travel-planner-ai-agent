package org.acme.helpers.flights;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class FlightFinderTool {

    @Inject
    Logger logger;

    @RestClient
    GoogleFlightsSearchService gFlightSearch;

    @ConfigProperty(name = "serpapi-key", defaultValue = "11111111")
    String serpapiKey;

    @ConfigProperty(name = "quarkus.serpapi.mock", defaultValue = "true")
    boolean mock;

    @Inject
    ObjectMapper objectMapper;

    private static DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public FlightResults findFlights(String departureIata, String arrivalIata,
                                     LocalDate departureDate, LocalDate returnDate) {

        logger.infof("Finding Flights for %s to %s at %s to %s",
                departureIata, arrivalIata, departureDate, returnDate);

        if (mock) {

            logger.warn("Using Mock data for finding flights");

            try {
                return objectMapper.readValue(FlightFinderTool.class
                        .getClassLoader()
                        .getResourceAsStream("/get_all_bcn_fco.json"),
                        FlightResults.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            final FlightSearchResponse flights = gFlightSearch.findFlight(departureIata,
                    arrivalIata,
                    departureDate,
                    returnDate, serpapiKey);

            final Set<FlightResults.Flight> outboundFlights = getFlights(flights);
            final Set<FlightResults.Flight> returnFlights = getReturnFlights(departureIata, arrivalIata, departureDate, returnDate, flights);

            return new FlightResults(outboundFlights, returnFlights);
        }
    }

    private Set<FlightResults.Flight> getReturnFlights(String departureIata, String arrivalIata, LocalDate departureDate, LocalDate returnDate, FlightSearchResponse flights) {
        return flights.bestFlights().stream()
                .limit(2)
                .map(flightOption -> {
                    String departureToken = flightOption.departureToken();
                    return gFlightSearch.findReturnFlight(departureIata,
                            arrivalIata,
                            departureDate,
                            returnDate, serpapiKey, departureToken);

                })
                .flatMap(fsr -> getFlights(fsr).stream())
                .collect(Collectors.toSet());
    }

    private static Set<FlightResults.Flight> getFlights(FlightSearchResponse flights) {
        return flights.bestFlights().stream()
                .limit(2)
                .map(flightOption -> {
                    // Only one flight as we select only direct flights
                    FlightSearchResponse.Flight flight = flightOption.flights().getFirst();

                    return new FlightResults.Flight(
                            flight.departureAirport().name(),
                            flight.arrivalAirport().name(),
                            flight.departureAirport().id(),
                            flight.arrivalAirport().id(),
                            LocalDateTime.parse(flight.departureAirport().time(), TIME_FORMATTER),
                            LocalDateTime.parse(flight.arrivalAirport().time(), TIME_FORMATTER),
                            flight.duration(),
                            flight.airplane(),
                            flight.airline(),
                            flightOption.price(),
                            flight.airlineLogo(),
                            flight.flightNumber()
                    );
                })
                .collect(Collectors.toSet());

    }
}
