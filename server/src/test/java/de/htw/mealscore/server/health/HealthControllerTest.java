package de.htw.mealscore.server.health;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

class HealthControllerTest {

    private final HealthController controller = new HealthController();

    @Test
    void healthReturnsUpStatus() {
        Map<String, Object> response = controller.health();

        assertThat(response)
                .containsEntry("status", "UP")
                .containsEntry("service", "mealscore-server")
                .containsKey("timestamp");
    }
}
