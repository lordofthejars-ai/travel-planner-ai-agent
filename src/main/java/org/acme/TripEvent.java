package org.acme;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.acme.dto.Payload;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TripEvent(String type, Payload payload) {
}
