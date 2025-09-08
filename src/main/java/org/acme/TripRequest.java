package org.acme;

import java.time.LocalDate;
import java.util.List;

public record TripRequest(String departure, String arrival,
                          LocalDate dateStart, LocalDate dateEnd, List<String> styles) {
}
