package org.acme.tools;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.rest.client.reactive.ClientQueryParam;
import io.quarkus.rest.client.reactive.ClientQueryParams;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestQuery;

@RegisterRestClient(configKey = "wikipedia")
public interface WikipediaService {

    @ClientQueryParams({
            @ClientQueryParam(name = "action", value = "query"),
            @ClientQueryParam(name = "format", value = "json"),
            @ClientQueryParam(name = "prop", value = "pageimages"),
            @ClientQueryParam(name = "piprop", value = "original|thumbnail"),
            @ClientQueryParam(name = "pithumbsize", value = "400"),
            @ClientQueryParam(name = "generator", value = "search"),
            @ClientQueryParam(name = "gsrnamespace", value = "6"),
            @ClientQueryParam(name = "inprop", value = "url"),
            @ClientQueryParam(name = "origin", value = "*")

    })
    @Path("/w/api.php")
    @GET
    WikiImageResponse searchImage(
            @RestQuery String gsrsearch, @RestQuery int gsrlimit
    );

    /*
     "https://en.wikipedia.org/w/api.php?action=query&format=json"
                   + "&prop=pageimages&piprop=original|thumbnail&pithumbsize=400"
                   + "&generator=search&gsrsearch=" + query + "&gsrlimit=5";
     */


}
