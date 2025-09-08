package org.acme.helpers.hotels;

import java.util.List;

public record HotelResults(List<Hotel> hotels) {

    public record Hotel(String name, Integer lowestRate, String imageUrl,
                        double overallRatings, int stars, List<String> amenities) {
    }

}
