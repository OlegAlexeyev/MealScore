package de.htw.mealscore.server.meal;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "meal_ingredients")
public class MealIngredientServerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "meal_id")
    private MealServerEntity meal;

    private double amount;
    private String unit;
    private Long foodServerId;

    private String snapshotName;
    private String snapshotCategory;
    private Double snapshotKcalPer100g;
    private Double snapshotProteinPer100g;
    private Double snapshotCarbsPer100g;
    private Double snapshotFatPer100g;
    private Double snapshotFiberPer100g;

    public Long getId() {
        return id;
    }

    public MealServerEntity getMeal() {
        return meal;
    }

    public void setMeal(MealServerEntity meal) {
        this.meal = meal;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Long getFoodServerId() {
        return foodServerId;
    }

    public void setFoodServerId(Long foodServerId) {
        this.foodServerId = foodServerId;
    }

    public String getSnapshotName() {
        return snapshotName;
    }

    public void setSnapshotName(String snapshotName) {
        this.snapshotName = snapshotName;
    }

    public String getSnapshotCategory() {
        return snapshotCategory;
    }

    public void setSnapshotCategory(String snapshotCategory) {
        this.snapshotCategory = snapshotCategory;
    }

    public Double getSnapshotKcalPer100g() {
        return snapshotKcalPer100g;
    }

    public void setSnapshotKcalPer100g(Double snapshotKcalPer100g) {
        this.snapshotKcalPer100g = snapshotKcalPer100g;
    }

    public Double getSnapshotProteinPer100g() {
        return snapshotProteinPer100g;
    }

    public void setSnapshotProteinPer100g(Double snapshotProteinPer100g) {
        this.snapshotProteinPer100g = snapshotProteinPer100g;
    }

    public Double getSnapshotCarbsPer100g() {
        return snapshotCarbsPer100g;
    }

    public void setSnapshotCarbsPer100g(Double snapshotCarbsPer100g) {
        this.snapshotCarbsPer100g = snapshotCarbsPer100g;
    }

    public Double getSnapshotFatPer100g() {
        return snapshotFatPer100g;
    }

    public void setSnapshotFatPer100g(Double snapshotFatPer100g) {
        this.snapshotFatPer100g = snapshotFatPer100g;
    }

    public Double getSnapshotFiberPer100g() {
        return snapshotFiberPer100g;
    }

    public void setSnapshotFiberPer100g(Double snapshotFiberPer100g) {
        this.snapshotFiberPer100g = snapshotFiberPer100g;
    }
}
