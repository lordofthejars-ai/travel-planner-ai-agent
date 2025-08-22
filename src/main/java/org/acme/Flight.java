package org.acme;

public record Flight(String airline, String logo, String origin,
     String destination, String date, String time,
     double price, String code, String duration, String arrivingTime) implements Payload {}

