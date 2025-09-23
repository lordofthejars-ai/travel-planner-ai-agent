package org.acme.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.declarative.Output;
import dev.langchain4j.agentic.declarative.ParallelAgent;
import dev.langchain4j.agentic.declarative.SubAgent;
import dev.langchain4j.service.V;
import io.quarkus.logging.Log;
import org.acme.TripRequest;
import org.acme.helpers.flights.FlightResults;
import org.acme.helpers.hotels.HotelResults;

public interface TransportAndAccomodationAgent {

    record TransportAccomodation(FlightResults flightResults, HotelResults hotelResults){}

    @ParallelAgent(outputName = "accomodation", subAgents = {
            @SubAgent(type = FlightExpert.class, outputName = "flights"),
            @SubAgent(type = HotelExpert.class, outputName = "hotels")
        })
    @Agent
    TransportAccomodation plan(TripRequest tripRequest);

    @Output
    static TransportAccomodation createPlans(@V("flights") FlightResults flightResults, @V("hotels") HotelResults hotelResults) {
        Log.info("Joining ");
        return new TransportAccomodation(flightResults, hotelResults);
    }

}
