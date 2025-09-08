package org.acme.helpers.flights;

import io.quarkus.cache.CacheResult;
import io.quarkus.rest.client.reactive.ClientQueryParam;
import io.quarkus.rest.client.reactive.ClientQueryParams;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestQuery;

import java.time.LocalDate;

@RegisterRestClient(configKey = "serpapi-flight")
public interface GoogleFlightsSearchService {

    @ClientQueryParams({
            @ClientQueryParam(name = "engine", value = "google_flights"),
            @ClientQueryParam(name = "hl", value = "en"),
            @ClientQueryParam(name = "gl", value = "es"),
            @ClientQueryParam(name = "currency", value = "EUR"),
            @ClientQueryParam(name = "stops", value = "1"),
            @ClientQueryParam(name = "type", value = "1")
            }
    )
    @Path("/search")
    @GET
    FlightSearchResponse findFlight(
                        @RestQuery String departure_id, @RestQuery String arrival_id,
                        @RestQuery LocalDate outbound_date, @RestQuery LocalDate return_date,
                        @RestQuery String api_key
    );

    @ClientQueryParams({
            @ClientQueryParam(name = "engine", value = "google_flights"),
            @ClientQueryParam(name = "hl", value = "en"),
            @ClientQueryParam(name = "gl", value = "es"),
            @ClientQueryParam(name = "currency", value = "EUR"),
            @ClientQueryParam(name = "stops", value = "1"),
            @ClientQueryParam(name = "type", value = "1")
    }
    )
    @Path("/search")
    @GET
    @CacheResult(cacheName = "return-flights-cache")
    FlightSearchResponse findReturnFlight(
            @RestQuery String departure_id, @RestQuery String arrival_id,
            @RestQuery LocalDate outbound_date, @RestQuery LocalDate return_date,
            @RestQuery String api_key, @RestQuery String departure_token
    );

    /*
    curl --get https://serpapi.com/search \
 -d engine="google_flights" \
 -d hl="en" \
 -d gl="es" \
 -d departure_id="CDG" \
 -d arrival_id="AUS" \
 -d outbound_date="2025-08-17" \
 -d return_date="2025-08-23" \
 -d currency="USD" \
 -d api_key="secret_api_key"
     */

}
