package org.acme;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.sse.Sse;
import jakarta.ws.rs.sse.SseEventSink;
import org.jboss.resteasy.reactive.RestStreamElementType;


@Path("/api/trip")
public class TripResource {

    @Inject
    Sse sse;

    @Inject TripOrchestrator orchestrator;

    @POST
    public Response createTrip(TripRequest req) {
        String id = orchestrator.register(req);
        return Response.ok(
                "{\"requestId\":\"" + id + "\"}").build();
    }

    @GET
    @Path("/stream/{requestId}")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public void stream(@PathParam("requestId") String requestId,
                       @Context SseEventSink sink) {
        orchestrator.stream(requestId, sse, sink);
    }

}
