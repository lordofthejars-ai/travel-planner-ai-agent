package org.acme.helpers.wikipedia;

import java.util.Map;

public record WikiImageResponse(Query query) {

    public record Query(
        Map<String, Page> pages) {}

    public record Page(
         String title,
         Thumbnail thumbnail, Original original) {}

    public record Thumbnail(
        String source,
        int width,
        int height) {}


    public record Original(
        String source,
        int width,
        int height) {}

}
