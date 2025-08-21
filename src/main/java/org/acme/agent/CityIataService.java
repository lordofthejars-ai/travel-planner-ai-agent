package org.acme.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@RegisterAiService
@ApplicationScoped
@SystemMessage("You are a system that gets the IATA code airport code from a city")
public interface CityIataService {

    @UserMessage("""
        Gets the airport IATA code from the city {city}.
        In the case of multiple airports in the same city returns the most popular one.
        
        Important return only the IATA code nothing else.
    """)
    String findIataCode(String city);
}
