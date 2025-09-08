package org.acme.helpers.hotels;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record HotelSearchResponse(List<Property> properties) {

    public record Property(
            String type,
            String name,

            @JsonProperty("total_rate") Rate totalRate,
            List<Image> images,
            @JsonProperty("overall_rating") Double overallRating,
            @JsonProperty("extracted_hotel_class") Integer extractedHotelClass,
            List<String> amenities
    ) {

        public Integer extractedHotelClass() {
            if (extractedHotelClass == null) {
                return Integer.valueOf(0);
            }

            return extractedHotelClass;
        }

    }

    public record Rate(
            @JsonProperty("extracted_lowest") Integer extractedLowest
    ) {}

    public record Image(
            String thumbnail
    ) {}

}
