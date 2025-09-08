package org.acme.agent;

import com.fasterxml.jackson.databind.JsonNode;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;

@RegisterAiService
@ApplicationScoped
@SystemMessage("You are a system that gets the IATA code airport code from a city")
public interface CityIataService {

    @UserMessage("""
        Gets the airport IATA codes from a list of cities separated by comma: {cities}.
        
        In the case of multiple airports in the same city returns the most popular one.
        In the case of a city without airport return the closest airport IATA code.
        
        Return the IATA code of all airports from the given cities in a JSON format where the key is the city, and the value the IATA code.
  
        
       The output is consumed by a JSON parser, so send only a JSON like the next one:
        
        
        {
          "Barcelona": "BCN",
          "London": "LGW"
        }
        
       
    """)
    String getIataCodes(List<String> cities);
}
