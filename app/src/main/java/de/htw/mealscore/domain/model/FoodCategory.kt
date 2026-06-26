package de.htw.mealscore.domain.model

enum class FoodCategory(val displayName: String) {
    FRUIT("Obst"),
    VEGETABLE("Gemüse"),
    GRAIN("Getreide"),
    DAIRY("Milchprodukte"),
    MEAT_FISH("Fleisch & Fisch"),
    FAT_OIL("Fette & Öle"),
    SPICE("Gewürze"),
    OTHER("Sonstiges"),
}
