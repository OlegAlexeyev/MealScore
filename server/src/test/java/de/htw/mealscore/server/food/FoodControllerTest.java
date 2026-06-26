package de.htw.mealscore.server.food;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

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
class FoodControllerTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FoodRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void postFoodCreatesFood() throws Exception {
        HttpResponse<String> response = send("POST", "/api/foods", foodJson("Haferflocken", "GRAIN"));
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(body.get("serverId").asLong()).isPositive();
        assertThat(body.get("name").asText()).isEqualTo("Haferflocken");
        assertThat(body.get("category").asText()).isEqualTo("GRAIN");
    }

    @Test
    void getFoodsUpdatedSinceReturnsChangedFood() throws Exception {
        repository.save(FoodMapper.apply(sampleDto("Reis", "GRAIN"), new FoodServerEntity(), 1000L));

        HttpResponse<String> response = send("GET", "/api/foods?updatedSince=999", null);
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body).hasSize(1);
        assertThat(body.get(0).get("name").asText()).isEqualTo("Reis");
    }

    @Test
    void putFoodUpdatesFood() throws Exception {
        FoodServerEntity food = repository.save(FoodMapper.apply(sampleDto("Alt", "OTHER"), new FoodServerEntity(), 1L));

        HttpResponse<String> response = send("PUT", "/api/foods/" + food.getId(), foodJson("Neu", "VEGETABLE"));
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body.get("name").asText()).isEqualTo("Neu");
        assertThat(body.get("category").asText()).isEqualTo("VEGETABLE");
    }

    @Test
    void deleteFoodArchivesFood() throws Exception {
        FoodServerEntity food = repository.save(FoodMapper.apply(sampleDto("Archiv", "OTHER"), new FoodServerEntity(), 1L));

        HttpResponse<String> response = send("DELETE", "/api/foods/" + food.getId(), null);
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

    private static FoodDto sampleDto(String name, String category) {
        return new FoodDto(null, "test-device", name, category, 100.0, 4.0, 20.0, 1.0, 2.0, java.util.List.of("test"), true, false, 0L, null);
    }

    private static String foodJson(String name, String category) {
        return """
                {
                  "ownerDeviceId": "test-device",
                  "name": "%s",
                  "category": "%s",
                  "kcalPer100g": 100.0,
                  "proteinPer100g": 4.0,
                  "carbsPer100g": 20.0,
                  "fatPer100g": 1.0,
                  "fiberPer100g": 2.0,
                  "tags": ["test"],
                  "isPublic": true,
                  "isArchived": false,
                  "updatedAt": 0,
                  "deletedAt": null
                }
                """.formatted(name, category);
    }
}
