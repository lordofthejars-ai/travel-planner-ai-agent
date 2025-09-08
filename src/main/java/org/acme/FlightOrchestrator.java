package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.agent.CityIataService;
import org.acme.helpers.flights.FlightFinderTool;
import org.acme.helpers.flights.FlightResults;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class FlightOrchestrator {

    @Inject
    CityIataService cityIataService;

    @Inject
    FlightFinderTool flightFinderTool;

    @Inject
    ObjectMapper objectMapper;

    public FlightResults planFlights(TripRequest tripRequest) throws JsonProcessingException {

        String iataCodesJson = cityIataService.getIataCodes(
                 List.of(tripRequest.departure(), tripRequest.arrival()));

        Map<String, String> iataCodes = objectMapper.readValue(iataCodesJson, Map.class);
        String iataDepartureCode = iataCodes.get(tripRequest.departure());
        String iataArrivalCode = iataCodes.get(tripRequest.arrival());

        return flightFinderTool.findFlights(iataDepartureCode, iataArrivalCode,
                tripRequest.dateStart(), tripRequest.dateEnd());

    }

}
