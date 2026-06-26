package de.htw.mealscore.server.planned;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class PlannedServerEdgeCaseTest {

    @Disabled("Geplanter Server-Randfalltest")
    @Test
    void postFoodRejectsInvalidNutritionValues() {
        // Prüfen, dass negative Nährwerte mit HTTP 400 und deutscher Validierungsmeldung abgelehnt werden.
    }

    @Disabled("Geplanter Server-Randfalltest")
    @Test
    void syncEndpointDoesNotReturnOlderDataWhenUpdatedSinceIsCurrent() {
        // Delta-Sync genauer prüfen: Daten mit updatedAt kleiner als updatedSince dürfen nicht zurückkommen.
    }

    @Disabled("Geplanter Server-Randfalltest")
    @Test
    void deleteMealKeepsArchivedMealInDeltaSync() {
        // Prüfen, dass archivierte Gerichte per Delta-Sync übertragen werden, damit Clients Löschungen mitbekommen.
    }

    @Disabled("Geplanter Server-Randfalltest")
    @Test
    void mealPostRejectsIngredientWithoutSnapshotAndFoodReference() {
        // Prüfen, ob ein MealIngredient ohne foodServerId und ohne foodSnapshot fachlich abgelehnt werden soll.
    }
}
