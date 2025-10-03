package org.acme.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agentic.Agent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.acme.TripRequest;
import org.acme.helpers.flights.FlightFinderTool;
import org.acme.helpers.flights.FlightResults;

import java.util.List;
import java.util.Map;

@Singleton
public class FlightExpert {

    @Inject
    CityIataService cityIataService;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    FlightFinderTool flightFinderTool;

    @Agent(value = "Finds flights from and to destination with the provided dates", outputName = "flights")
    public FlightResults findFlights(TripRequest tripRequest) throws JsonProcessingException {

        String iataCodesJson = cityIataService.getIataCodes(
                List.of(tripRequest.departure(), tripRequest.arrival()));

        Map<String, String> iataCodes = objectMapper.readValue(iataCodesJson, Map.class);
        String iataDepartureCode = iataCodes.get(tripRequest.departure());
        String iataArrivalCode = iataCodes.get(tripRequest.arrival());

        return flightFinderTool.findFlights(iataDepartureCode, iataArrivalCode,
                tripRequest.dateStart(), tripRequest.dateEnd());
    }


}
