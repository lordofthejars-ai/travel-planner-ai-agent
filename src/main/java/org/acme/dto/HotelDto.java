package org.acme.dto;

public record HotelDto(String name, String image, double rating, double price, String amenities) implements Payload {
}
