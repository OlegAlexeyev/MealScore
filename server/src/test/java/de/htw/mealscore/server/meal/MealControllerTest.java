package de.htw.mealscore.server.meal;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MealControllerTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MealRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void postMealCreatesMeal() throws Exception {
        HttpResponse<String> response = send("POST", "/api/meals", mealJson("Bowl", "LUNCH"));
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(body.get("serverId").asLong()).isPositive();
        assertThat(body.get("name").asText()).isEqualTo("Bowl");
        assertThat(body.get("ingredients")).hasSize(1);
        assertThat(body.get("ingredients").get(0).get("foodSnapshot").get("name").asText()).isEqualTo("Reis");
    }

    @Test
    void getMealsUpdatedSinceFiltersOldMeals() throws Exception {
        repository.save(MealMapper.apply(sampleDto("Alt", "LUNCH"), new MealServerEntity(), 100L));
        repository.save(MealMapper.apply(sampleDto("Neu", "DINNER"), new MealServerEntity(), 200L));

        HttpResponse<String> response = send("GET", "/api/meals?updatedSince=150", null);
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body).hasSize(1);
        assertThat(body.get(0).get("name").asText()).isEqualTo("Neu");
    }

    @Test
    void putMealUpdatesMeal() throws Exception {
        MealServerEntity meal = repository.save(MealMapper.apply(sampleDto("Alt", "LUNCH"), new MealServerEntity(), 1L));

        HttpResponse<String> response = send("PUT", "/api/meals/" + meal.getId(), mealJson("Neu", "DINNER"));
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body.get("name").asText()).isEqualTo("Neu");
        assertThat(body.get("category").asText()).isEqualTo("DINNER");
    }

    @Test
    void deleteMealArchivesMeal() throws Exception {
        MealServerEntity meal = repository.save(MealMapper.apply(sampleDto("Archiv", "LUNCH"), new MealServerEntity(), 1L));

        HttpResponse<String> response = send("DELETE", "/api/meals/" + meal.getId(), null);
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body.get("isArchived").asBoolean()).isTrue();
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpRequest request = body == null
                ? builder.method(method, HttpRequest.BodyPublishers.noBody()).build()
                : builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static MealDto sampleDto(String name, String category) {
        return new MealDto(
                null,
                "test-device",
                name,
                category,
                "Testnotiz",
                1,
                8.0,
                true,
                false,
                0L,
                null,
                List.of(new MealIngredientDto(100.0, "GRAM", 1L, null)));
    }

    private static String mealJson(String name, String category) {
        return """
                {
                  "ownerDeviceId": "test-device",
                  "name": "%s",
                  "category": "%s",
                  "notes": "Testnotiz",
                  "portions": 1,
                  "lastScore": 8.0,
                  "isPublic": true,
                  "isArchived": false,
                  "updatedAt": 0,
                  "deletedAt": null,
                  "ingredients": [
                    {
                      "amount": 100.0,
                      "unit": "GRAM",
                      "foodServerId": 1,
                      "foodSnapshot": {
                        "serverId": 1,
                        "ownerDeviceId": "test-device",
                        "name": "Reis",
                        "category": "GRAIN",
                        "kcalPer100g": 130.0,
                        "proteinPer100g": 2.7,
                        "carbsPer100g": 28.0,
                        "fatPer100g": 0.3,
                        "fiberPer100g": 0.4,
                        "tags": ["test"],
                        "isPublic": true,
                        "isArchived": false,
                        "updatedAt": 0,
                        "deletedAt": null
                      }
                    }
                  ]
                }
                """.formatted(name, category);
    }
}
