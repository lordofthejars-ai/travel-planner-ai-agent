package org.acme.agent;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

public record Itineraries(List<Itinerary> itineraries) {
    public record Itinerary(String title, String description,
                            LocalDateTime when, URI image) {
    }
}
