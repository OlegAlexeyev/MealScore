package de.htw.mealscore.data.remote

import de.htw.mealscore.data.remote.dto.FoodDto
import de.htw.mealscore.data.remote.dto.HealthDto
import de.htw.mealscore.data.remote.dto.MealDto
import de.htw.mealscore.data.remote.dto.SyncDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RemoteApi {

    @GET("api/health")
    suspend fun getHealth(): HealthDto

    @GET("api/foods")
    suspend fun getFoods(@Query("updatedSince") updatedSince: Long? = null): List<FoodDto>

    @GET("api/foods/{id}")
    suspend fun getFood(@Path("id") id: Long): FoodDto

    @POST("api/foods")
    suspend fun postFood(@Body food: FoodDto): FoodDto

    @PUT("api/foods/{id}")
    suspend fun putFood(@Path("id") id: Long, @Body food: FoodDto): FoodDto

    @DELETE("api/foods/{id}")
    suspend fun deleteFood(@Path("id") id: Long): FoodDto

    @GET("api/meals")
    suspend fun getMeals(@Query("updatedSince") updatedSince: Long? = null): List<MealDto>

    @GET("api/meals/{id}")
    suspend fun getMeal(@Path("id") id: Long): MealDto

    @POST("api/meals")
    suspend fun postMeal(@Body meal: MealDto): MealDto

    @PUT("api/meals/{id}")
    suspend fun putMeal(@Path("id") id: Long, @Body meal: MealDto): MealDto

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(@Path("id") id: Long): MealDto

    @GET("api/sync")
    suspend fun getSync(@Query("updatedSince") updatedSince: Long = 0L): SyncDto
}
