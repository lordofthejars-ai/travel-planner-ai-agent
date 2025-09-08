package org.acme.helpers.hotels;


import io.quarkus.rest.client.reactive.ClientQueryParam;
import io.quarkus.rest.client.reactive.ClientQueryParams;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestQuery;

import java.time.LocalDate;

@RegisterRestClient(configKey = "serpapi-hotel")
public interface GoogleHotelsSearchService {

    @ClientQueryParams({
            @ClientQueryParam(name = "engine", value = "google_hotels"),
            @ClientQueryParam(name = "hl", value = "en"),
            @ClientQueryParam(name = "gl", value = "es"),
            @ClientQueryParam(name = "currency", value = "EUR"),
    }
    )
    @Path("/search")
    @GET
    HotelSearchResponse findHotel(
            @RestQuery String q,
            @RestQuery LocalDate check_in_date, @RestQuery LocalDate check_out_date,
            @RestQuery String api_key
    );
}
