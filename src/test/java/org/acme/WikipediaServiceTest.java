package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.tools.WikiImageResponse;
import org.acme.tools.WikipediaService;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class WikipediaServiceTest {

    @RestClient
    WikipediaService wikipediaService;

    @Test
    public void shouldGetImagesFromWikimedia() throws JsonProcessingException {
        WikiImageResponse sagradaFamilliaBarcelona = wikipediaService.searchImage("intitle:Sagrada Famillia Barcelona", 1);
        System.out.println(sagradaFamilliaBarcelona);
    }

}