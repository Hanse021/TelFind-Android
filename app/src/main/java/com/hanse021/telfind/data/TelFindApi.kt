package com.hanse021.telfind.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface TelFindApi {
    @GET("api/health") suspend fun health(): Map<String, Any>
    @POST("api/auth/login") suspend fun login(@Body body: Map<String, String>): LoginResponse
    @GET("api/auth/me") suspend fun me(): UserResponse
    @POST("api/auth/logout") suspend fun logout(): MessageResponse
    @GET("api/meta") suspend fun meta(): MetaResponse

    @GET("api/reports") suspend fun reports(
        @Query("search") search: String? = null,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
        @Query("mine") mine: String? = null
    ): ReportsResponse
    @GET("api/reports/{id}") suspend fun report(@Path("id") id: Int): ReportResponse
    @Multipart
    @POST("api/reports")
    suspend fun createReport(
        @Part("type") type: RequestBody,
        @Part("itemName") itemName: RequestBody,
        @Part("categoryId") categoryId: RequestBody,
        @Part("description") description: RequestBody,
        @Part("locationId") locationId: RequestBody,
        @Part("incidentDate") incidentDate: RequestBody,
        @Part("incidentTime") incidentTime: RequestBody,
        @Part("verificationQuestion") verificationQuestion: RequestBody?,
        @Part("verificationAnswer") verificationAnswer: RequestBody?,
        @Part photo: MultipartBody.Part?
    ): MessageResponse
    @PATCH("api/reports/{id}/status") suspend fun updateReportStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): MessageResponse

    @GET("api/matches") suspend fun matches(): MatchesResponse
    @GET("api/claims") suspend fun claims(): ClaimsResponse
    @POST("api/claims") suspend fun createClaim(@Body body: Map<String, Any>): MessageResponse
    @PATCH("api/claims/{id}/status") suspend fun updateClaimStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): MessageResponse

    @GET("api/schedules") suspend fun schedules(): SchedulesResponse
    @POST("api/schedules") suspend fun createSchedule(@Body body: Map<String, Any>): MessageResponse
    @PATCH("api/schedules/{id}/status") suspend fun updateScheduleStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): MessageResponse

    @GET("api/notifications") suspend fun notifications(): NoticesResponse
    @PATCH("api/notifications/{id}/read") suspend fun markNotificationRead(@Path("id") id: Int): MessageResponse
    @PATCH("api/notifications/read-all") suspend fun markAllNotificationsRead(): MessageResponse
    @GET("api/profile") suspend fun profile(): UserResponse
    @PUT("api/profile") suspend fun updateProfile(@Body body: Map<String, String>): UserResponse
    @GET("api/registered-items") suspend fun registeredItems(): RegisteredItemsResponse
    @POST("api/registered-items") suspend fun createRegisteredItem(@Body body: Map<String, Any>): MessageResponse
    @DELETE("api/registered-items/{id}") suspend fun deleteRegisteredItem(@Path("id") id: Int): MessageResponse

    @GET("api/admin/stats") suspend fun adminStats(): AdminStats
    @GET("api/admin/users") suspend fun adminUsers(): AdminUsersResponse
    @POST("api/admin/{kind}") suspend fun createAdminMaster(
        @Path("kind") kind: String,
        @Body body: Map<String, String>
    ): MessageResponse
    @PUT("api/admin/{kind}/{id}") suspend fun updateAdminMaster(
        @Path("kind") kind: String,
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): MessageResponse
    @DELETE("api/admin/{kind}/{id}") suspend fun deleteAdminMaster(
        @Path("kind") kind: String,
        @Path("id") id: Int
    ): MessageResponse
    @PATCH("api/admin/users/{id}") suspend fun updateAdminUser(
        @Path("id") id: Int,
        @Body body: Map<String, Any>
    ): MessageResponse
}
