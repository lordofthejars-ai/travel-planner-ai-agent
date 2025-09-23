package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agentic.AgenticServices;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.sse.OutboundSseEvent;
import jakarta.ws.rs.sse.Sse;
import jakarta.ws.rs.sse.SseEventSink;
import org.acme.agent.FlightExpert;
import org.acme.agent.HotelExpert;
import org.acme.agent.TransportAndAccomodationAgent;
import org.acme.dto.ErrorDto;
import org.acme.dto.FlightDto;
import org.acme.dto.HotelDto;
import org.acme.dto.ItineraryDto;
import org.acme.dto.Payload;
import org.acme.helpers.flights.FlightResults;
import org.acme.helpers.hotels.HotelResults;
import org.jboss.logging.Logger;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@ApplicationScoped
public class TripOrchestrator {

    /**@Inject
    FlightOrchestrator flightOrchestrator;

    @Inject
    HotelOrchestrator hotelOrchestrator;**/

    @Inject
    ItineraryOrchestrator itineraryOrchestrator;

    @Inject
    Logger logger;

    @Inject
    ObjectMapper mapper;

    // store requests by id (for demo)
    private final Map<String, TripRequest> requests = new ConcurrentHashMap<>();

    public String register(TripRequest req) {
        String id = UUID.randomUUID().toString();

        logger.infof(">>> Registering Trip with id %s for trip %s to %s",
                id, req.departure(), req.arrival());

        requests.put(id, req);
        return id;
    }

    public void stream(String requestId, Sse sse, SseEventSink sink) {
        TripRequest req = requests.get(requestId);
        if (req == null) {
            sendJson(sse, sink, new TripEvent("error", new ErrorDto("Invalid requestId")));
            sink.close();
            return;
        }

        logger.info(">>>> Finding Flights and Hotels");
        BestFlights bestFlights = findFlightAndHotels(sse, sink, req);

        logger.info(">>>> Finding Itineraries");
        findItineraries(sse, sink, req, bestFlights);
    }

    private void findItineraries(Sse sse, SseEventSink sink,
                                 TripRequest req, BestFlights bestFlights) {

        String itinerary = this.itineraryOrchestrator
                .planItinerary(req, bestFlights.bestOutboundTime(),
                        bestFlights.bestReturnTime());

        sendJson(sse, sink, new TripEvent("activity", new ItineraryDto(itinerary)));

    }


    /**@Inject
    ExecutorService executorService;**/

    @Inject
    TransportAndAccomodationAgent transportAndAccomodationAgent;

    /**@Inject
    FlightExpert flightExpert;

    @Inject
    HotelExpert hotelExpert;**/

    private BestFlights findFlightAndHotels(Sse sse, SseEventSink sink, TripRequest req) {

        /**TransportAndAccomodationAgent transportAndAccomodationAgent = AgenticServices
                .parallelBuilder(TransportAndAccomodationAgent.class)
                .executor(executorService)
                .subAgents(flightExpert, hotelExpert)
                .outputName("accomodation")
                .output(agentScope -> {
                    FlightResults flights = agentScope.readState("flights", new FlightResults(Set.of(), Set.of()));
                    HotelResults hotels = agentScope.readState("hotels", new HotelResults(List.of()));
                    return new TransportAndAccomodationAgent.TransportAccomodation(flights, hotels);
                })
                .build();**/

        TransportAndAccomodationAgent.TransportAccomodation transportAccomodation = transportAndAccomodationAgent.plan(req);

        FlightResults flightResults = transportAccomodation.flightResults();
        List<FlightDto> listOfFlights = toListOfFlights(flightResults);

        for(FlightDto flightDto : listOfFlights) {
            sendJson(sse, sink, new TripEvent("flight", flightDto));
        }

        Optional<FlightResults.Flight> bestOutboundFlight = flightResults.outboundFlights()
                    .stream()
                    .min(Comparator.comparing(FlightResults.Flight::arrivalTime));

        Optional<FlightResults.Flight> bestReturnFlight = flightResults.returnFlights()
                    .stream()
                    .max(Comparator.comparing(FlightResults.Flight::departureTime));

        BestFlights bestFlights = new BestFlights(bestOutboundFlight.get(), bestReturnFlight.get());

        HotelResults hotelResults = transportAccomodation.hotelResults();
        List<HotelDto> listOfHotels = toListOfHotels(hotelResults);

        for(HotelDto hotelDto : listOfHotels) {
            sendJson(sse, sink, new TripEvent("hotel", hotelDto));
        }

        return bestFlights;

    }

    private List<HotelDto> toListOfHotels(HotelResults hotelResults) {
        return hotelResults.hotels()
                .stream()
                .map(h -> new HotelDto(
                        h.name(),
                        h.imageUrl(),
                        h.overallRatings(),
                        h.lowestRate(),
                        String.join(",", h.amenities())
                ))
                .toList();
    }

    private record BestFlights(FlightResults.Flight bestOutboundFlight, FlightResults.Flight bestReturnFlight) {
        public LocalTime bestOutboundTime() {
            return bestOutboundFlight.arrivalTime().toLocalTime();
        }

        public LocalTime bestReturnTime() {
            return bestReturnFlight.departureTime().toLocalTime();
        }
    }

    private List<FlightDto> toListOfFlights(FlightResults flightResults) {

        List<FlightDto> flights = new LinkedList<>();
        flights.addAll(toFlights(flightResults.outboundFlights()));
        flights.addAll(toFlights(flightResults.returnFlights()));

        return flights;
    }

    private List<FlightDto> toFlights(Set<FlightResults.Flight> flights) {
        return flights.stream()
                .map(f -> new FlightDto(
                        f.airline(), f.airlineLogo(), f.departureAirport(), f.arrivalAirport(),
                        f.departureTime().toLocalDate().toString(), f.departureTime().toLocalTime().toString(),
                        f.price(), f.flightNumber(), f.duration(), f.arrivalTime().toLocalTime().toString())
                )
                .toList();
    }


    private void sendJson(Sse sse, SseEventSink sink, TripEvent evt) {
        try {
            String json = mapper.writeValueAsString(evt);
            OutboundSseEvent sseEvent = sse.newEventBuilder()
                    .name("message")
                    .mediaType(jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                    .data(String.class, json)
                    .build();
            sink.send(sseEvent);
            if ("done".equals(evt.type())) sink.close();
        } catch (Exception e) {
            OutboundSseEvent err = sse.newEventBuilder()
                    .name("message")
                    .mediaType(jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                    .data(String.class, "{\"type\":\"error\",\"payload\":{\"message\":\"" + e.getMessage() + "\"}}")
                    .build();
            sink.send(err);
            sink.close();
        }
    }

}
