package de.htw.mealscore.server.sync;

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
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import de.htw.mealscore.server.food.FoodDto;
import de.htw.mealscore.server.food.FoodMapper;
import de.htw.mealscore.server.food.FoodRepository;
import de.htw.mealscore.server.food.FoodServerEntity;
import de.htw.mealscore.server.meal.MealDto;
import de.htw.mealscore.server.meal.MealMapper;
import de.htw.mealscore.server.meal.MealRepository;
import de.htw.mealscore.server.meal.MealServerEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SyncControllerTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private MealRepository mealRepository;

    @BeforeEach
    void setUp() {
        mealRepository.deleteAll();
        foodRepository.deleteAll();
    }

    @Test
    void getSyncReturnsFoodsAndMealsUpdatedSince() throws Exception {
        foodRepository.save(FoodMapper.apply(foodDto("Reis"), new FoodServerEntity(), 100L));
        mealRepository.save(MealMapper.apply(mealDto("Bowl"), new MealServerEntity(), 200L));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/sync?updatedSince=150"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode body = objectMapper.readTree(response.body());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(body.get("foods")).hasSize(0);
        assertThat(body.get("meals")).hasSize(1);
        assertThat(body.get("meals").get(0).get("name").asText()).isEqualTo("Bowl");
        assertThat(body.get("serverTime").asLong()).isPositive();
    }

    private static FoodDto foodDto(String name) {
        return new FoodDto(null, "test-device", name, "GRAIN", 130.0, 2.7, 28.0, 0.3, 0.4, List.of("test"), true, false, 0L, null);
    }

    private static MealDto mealDto(String name) {
        return new MealDto(null, "test-device", name, "LUNCH", "", 1, 8.0, true, false, 0L, null, List.of());
    }
}
