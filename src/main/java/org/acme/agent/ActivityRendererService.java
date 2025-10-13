package org.acme.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.agent.AgentRequest;
import dev.langchain4j.agentic.declarative.BeforeAgentInvocation;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkus.logging.Log;

public interface ActivityRendererService {

    @SystemMessage("""
            You are a specialist agent in charge of transforming a JSON document representing
            a trip itinerary to a markdown document
            """)
    @UserMessage("""
            
            Transform the JSON document to markdown format.
            The document is a list of elements representing an activity on a trip itinerary.
            
            Each activity has a title, a description, a time (in ISO-8601), and an image of the activity.
            
            Moreover, at the bottom of the document put a block summarizing in a narrative way the important activities.
            
            This markdown document will be embedded into an HTML page.
            Important: Return only the markdown document, no comments, or content embedded in another markdown block
            
            The JSON document to transform is: {itineraries}
           
            """)
    @Agent("Renders an itinerary in JSON document as markdown document")
    String renderToMarkdown(String itineraries);

    @BeforeAgentInvocation
    static void beforeAgentInvocation(AgentRequest request) {
        Log.infof("Rendering to Markdown %s", request.inputs().get("itineraries"));
    }

}
