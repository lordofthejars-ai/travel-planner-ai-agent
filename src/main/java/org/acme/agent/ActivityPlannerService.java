package org.acme.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.agent.AgentResponse;
import dev.langchain4j.agentic.declarative.AfterAgentInvocation;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.ToolBox;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.helpers.wikipedia.WikipediaTools;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@SystemMessage("""
        You are a smart travel planner. Your job is to help users plan their trips.
        You may call available tools to propose activities.
        
        You have a tool to find an image about the proposed activities. 
           
        """)
public interface ActivityPlannerService {

    @UserMessage("""
            
            Create a trip itinerary for the user based on the user's interests: {interests}.
            
            I want to go to {destination} from {departure} to return on {arrival} dates.
            
            You need to be aware when planning activities of arrival time {arrivalTime}.
            
            The departure date is {arrival} and time to get back home is at {departureTime}, plan activities for that day accordantly as might not be a completed day to plan activities.
            
            Moreover, you should provide a photo for each activity; you have a tool that returns a URL for the given activity.
            Be sure to always provide to the tool the activity name appended with the {destination} location.
            
            The returned itinerary should contain an ordered list by time of all elements with a title, a description, the day and time (in ISO-8601), and the image URL.
            All in a JSON document.
            
            An example of document is: 
            
            {
                "itineraries": [
                        {
                            "title": "Sagrada Familia",
                            "when": "2007-12-03T10:15:30",
                            "description": "Visit to Sagrada Famillia to admire the towers",
                            "image": "http://myimage.com/555.jpg"
                        }
                ]  
            }
            
            Important: Only return the JSON document, no text or markdown format.
            """)
    @Agent("Creates a trip itinerary from a location and days")
    @McpToolBox("wikimedia")
    String createItinerary(String destination,
                                    LocalDate departure,
                                    LocalDate arrival,
                                    LocalTime arrivalTime,
                                    LocalTime departureTime,
                                    String interests);

    @AfterAgentInvocation
    static void afterAgentInvocation(AgentResponse response) {
        Log.infof("Generated itinerary: %s",
                response.output());
    }

}
