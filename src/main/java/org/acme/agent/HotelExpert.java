package org.acme.agent;

import dev.langchain4j.agentic.Agent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.TripRequest;
import org.acme.helpers.hotels.HotelFinderTool;
import org.acme.helpers.hotels.HotelResults;


@ApplicationScoped
public class HotelExpert {

    @Inject
    HotelFinderTool hotelFinderTool;

    @Agent(value = "Finds hotels at the destination with the provided dates", outputName = "hotels")
    public HotelResults findHotels(TripRequest tripRequest) {
        return hotelFinderTool.findHotels(tripRequest.arrival(),
                tripRequest.dateStart(), tripRequest.dateEnd());
    }

}
