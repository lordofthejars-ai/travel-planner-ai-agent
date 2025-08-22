package org.acme;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.sse.OutboundSseEvent;
import jakarta.ws.rs.sse.Sse;
import jakarta.ws.rs.sse.SseEventSink;
import org.jboss.logging.Logger;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class TripOrchestrator {

    @Inject
    Logger logger;

    @Inject
    ObjectMapper mapper;

    // store requests by id (for demo)
    private final Map<String, TripRequest> requests = new ConcurrentHashMap<>();

    public String register(TripRequest req) {
        String id = UUID.randomUUID().toString();

        System.out.println(req);

        logger.infof(">>> Registering Trip with id %s", id);

        requests.put(id, req);
        return id;
    }

    public void stream(String requestId, Sse sse, SseEventSink sink) {
        TripRequest req = requests.get(requestId);
        if (req == null) {
            sendJson(sse, sink, new TripEvent("error", new Error("Invalid requestId")));
            sink.close();
            return;
        }

        sendJson(sse, sink, new TripEvent("flight",
                new Flight("Air Europa", "https://logo.clearbit.com/aireuropa.com",
                        req.departure(), req.arrival(), req.dateStart().format(DateTimeFormatter.ISO_DATE), "21:05", 141.20, "AE-125", "1h 55m", "23:00")));
    }

    private void sendJson(Sse sse, SseEventSink sink, TripEvent evt) {
        try {
            String json = mapper.writeValueAsString(evt);
            OutboundSseEvent sseEvent = sse.newEventBuilder()
                    .name("message")
                    .mediaType(jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                    .data(String.class, json)
                    .build();
            sink.send(sseEvent);
            if ("done".equals(evt.type())) sink.close();
        } catch (Exception e) {
            OutboundSseEvent err = sse.newEventBuilder()
                    .name("message")
                    .mediaType(jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                    .data(String.class, "{\"type\":\"error\",\"payload\":{\"message\":\"" + e.getMessage() + "\"}}")
                    .build();
            sink.send(err);
            sink.close();
        }
    }

}
