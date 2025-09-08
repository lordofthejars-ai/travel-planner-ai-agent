package org.acme.dto;

public record FlightDto(String airline, String logo, String origin,
     String destination, String date, String time,
     double price, String code, int duration, String arrivingTime) implements Payload {

}

