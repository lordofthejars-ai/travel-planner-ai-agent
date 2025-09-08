package org.acme;


import io.quarkus.test.junit.QuarkusTest;
import org.acme.helpers.wikipedia.WikiImageResponse;
import org.acme.helpers.wikipedia.WikipediaService;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;


@QuarkusTest
class WikipediaServiceTest {

    @RestClient
    WikipediaService wikipediaService;

    @Test
    public void shouldGetImagesFromWikimedia() {
        WikiImageResponse sagradaFamilliaBarcelona = wikipediaService.searchImage("intitle:Sagrada Famillia Barcelona", 1);
        assertThat(sagradaFamilliaBarcelona.query().pages()).hasSize(1);
    }

}