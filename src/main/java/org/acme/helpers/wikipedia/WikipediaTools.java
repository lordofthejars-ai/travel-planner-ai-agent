package org.acme.helpers.wikipedia;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;

@ApplicationScoped
public class WikipediaTools {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(WikipediaTools.class);

    @RestClient
    WikipediaService wikipediaService;

    @Inject
    Logger logger;

    @Tool("Find an image for an activity or a place and return the URL of the image")
    public String findImage(@P("activity or place to find an image") String activity) {

        logger.infof("Finding images for %s", activity);

        WikiImageResponse wikiImageResponse = wikipediaService.searchImage("intitle:" + activity, 1);
        WikiImageResponse.Query query = wikiImageResponse.query();

        String url = "";

        if (query != null) {

            Map<String, WikiImageResponse.Page> pages = query.pages();
            Iterator<WikiImageResponse.Page> pageIterator = pages.values().iterator();

            if (pageIterator.hasNext()) {
                WikiImageResponse.Page page = pageIterator.next();
                url = page.thumbnail().source();
            }
        }

        logger.infof("Image found %s.", url);

        return url;
    }

}
