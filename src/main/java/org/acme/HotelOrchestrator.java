package org.acme;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.helpers.hotels.HotelFinderTool;
import org.acme.helpers.hotels.HotelResults;

@ApplicationScoped
public class HotelOrchestrator {

    @Inject
    HotelFinderTool hotelFinderTool;

    public HotelResults planHotels(TripRequest req) {
        return this.hotelFinderTool.findHotels(req.arrival(),
                req.dateStart(), req.dateEnd());
    }

}
