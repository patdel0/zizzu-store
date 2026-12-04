package com.zizzu.taxonomies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.zizzu.products.ProductRepository;
import com.zizzu.taxonomies.dto.TaxonomyRequest;
import com.zizzu.taxonomies.dto.TaxonomyResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@WithMockUser(authorities = "write")
public class TaxonomyControllerTest {

  @ServiceConnection
  private static final MySQLContainer MYSQL = new MySQLContainer("mysql:latest").withReuse(true);

  static {
    MYSQL.start();
  }

  private RestTestClient client;

  @Autowired private WebApplicationContext context;

  @Autowired private ProductRepository productRepository;

  @Autowired private TaxonomyRepository taxonomyRepository;

  public EntityExchangeResult<TaxonomyResponse> createTaxonomy(String name) {
    return client
        .post()
        .uri("/taxonomies")
        .header("Content-Type", "application/json")
        .body(new TaxonomyRequest(name))
        .exchange()
        .returnResult(TaxonomyResponse.class);
  }

  @BeforeEach
  public void setUp() {
    MockMvc mvc =
        MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .defaultRequest(get("/").with(csrf()))
            .build();

    client = RestTestClient.bindTo(mvc).build();

    productRepository.deleteAll();
    taxonomyRepository.deleteAll();
  }

  @Nested
  class CreateTaxonomy {
    @Test
    void shouldReturnCreatedWhenTaxonomyCreated() {
      EntityExchangeResult<TaxonomyResponse> result = createTaxonomy("Cotton");

      Integer id = result.getResponseBody().id();
      Taxonomy taxonomy = taxonomyRepository.findById(id).orElseThrow();

      assertEquals((HttpStatus.CREATED), result.getStatus());
      assertEquals("Cotton", taxonomy.getName());
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreEmpty() {
      EntityExchangeResult<TaxonomyResponse> result = createTaxonomy("");

      List<Taxonomy> taxonomies = taxonomyRepository.findAll();

      assertEquals(HttpStatus.BAD_REQUEST, result.getStatus());
      assertEquals(0, taxonomies.size());
    }

    @Test
    void cannotCreateTaxonomiesWithSameName() {
      createTaxonomy("unique-name");
      EntityExchangeResult<TaxonomyResponse> duplicate = createTaxonomy("unique-name");

      List<Taxonomy> taxonomies = taxonomyRepository.findAll();

      assertEquals(HttpStatus.CONFLICT, duplicate.getStatus());
      assertEquals(1, taxonomies.size());
    }
  }

  @Nested
  class GetTaxonomy {
    @Test
    void shouldReturnTaxonomyById() {
      EntityExchangeResult<TaxonomyResponse> taxonomyCreated = createTaxonomy("Lingerie");

      Integer id = taxonomyCreated.getResponseBody().id();

      EntityExchangeResult<TaxonomyResponse> result =
          client.get().uri("/taxonomies/" + id).exchange().returnResult(TaxonomyResponse.class);

      assertEquals(taxonomyCreated.getResponseBody(), result.getResponseBody());
    }
  }

  @Nested
  class ListTaxonomies {
    @BeforeEach
    void setUp() {
      for (int n = 1; n <= 30; n++) {
        createTaxonomy("Lingerie " + n);
      }
    }

    public List<TaxonomyResponse> getTaxonomies(String params) {
      return client
          .get()
          .uri("/taxonomies?" + params)
          .exchange()
          .returnResult(new ParameterizedTypeReference<List<TaxonomyResponse>>() {})
          .getResponseBody();
    }

    @Test
    void shouldHandlePaginationParams() {
      List<TaxonomyResponse> result = getTaxonomies("page=1&size=10");

      assertEquals(10, result.size());
      assertEquals("Lingerie 19", result.get(0).name());
      assertEquals("Lingerie 27", result.get(9).name());
    }

    @Test
    void shouldReturnAllTaxonomies() {
      List<TaxonomyResponse> result = getTaxonomies(null);

      List<TaxonomyResponse> taxonomies =
          taxonomyRepository.findAll().stream().map(TaxonomyResponse::from).toList();

      assertEquals(30, taxonomies.size());
      assertEquals(taxonomies, result);
    }

    @Test
    @DisplayName("Returns taxonomies whose name CONTAINS the search term")
    void shouldReturnTaxonomiesMatchingByName() {
      List<TaxonomyResponse> result = getTaxonomies("name=lingerie 1");

      assertEquals(11, result.size());
      assertEquals("Lingerie 1", result.get(0).name());
      assertEquals("Lingerie 10", result.get(1).name());
    }
  }

  @Nested
  class UpdateTaxonomy {
    @Test
    void shouldReturnUpdatedTaxonomy() {
      EntityExchangeResult<TaxonomyResponse> createdTaxonomy = createTaxonomy("Cotton");

      Integer id = createdTaxonomy.getResponseBody().id();

      EntityExchangeResult<TaxonomyResponse> updatedTaxonomy =
          client
              .put()
              .uri("/taxonomies/" + id)
              .header("Content-Type", "application/json")
              .body(new TaxonomyRequest("Setin"))
              .exchange()
              .returnResult(TaxonomyResponse.class);

      Taxonomy taxonomy = taxonomyRepository.findById(id).orElseThrow();

      assertEquals(HttpStatus.OK, updatedTaxonomy.getStatus());
      assertNotEquals(updatedTaxonomy.getResponseBody(), createdTaxonomy.getResponseBody());
      assertEquals("Setin", taxonomy.getName());
    }

    @Test
    void cannotUpdateNameToOneAlreadyUsed() {
      createTaxonomy("tax1");
      int id = createTaxonomy("tax2").getResponseBody().id();
      EntityExchangeResult<TaxonomyResponse> updatedResponse =
          client
              .put()
              .uri("/taxonomies/" + id)
              .header("Content-Type", "application/json")
              .body(new TaxonomyRequest("tax1"))
              .exchange()
              .returnResult(TaxonomyResponse.class);

      List<Taxonomy> taxonomies = taxonomyRepository.findAll();

      assertEquals(HttpStatus.CONFLICT, updatedResponse.getStatus());
      assertEquals(2, taxonomies.size());
    }
  }

  @Nested
  class DeleteTaxonomy {

    @Test
    void shouldReturnTaxonomyDeletion() {
      EntityExchangeResult<TaxonomyResponse> createdTaxonomy = createTaxonomy("Cotton");

      Integer id = createdTaxonomy.getResponseBody().id();

      EntityExchangeResult<String> deletedTaxonomy =
          client.delete().uri("/taxonomies/" + id).exchange().returnResult(String.class);

      boolean taxonomy = taxonomyRepository.existsById(id);

      assertFalse(taxonomy);
    }
  }
}
