package com.hanse021.telfind.data

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String,
    val active: Boolean = true
)

data class LoginResponse(val token: String, val user: User)
data class UserResponse(val user: User)
data class MessageResponse(val message: String, val id: Int? = null)

data class Category(val id: Int, val name: String, val description: String? = "")
data class SchoolLocation(val id: Int, val name: String, val description: String? = "")
data class StorageLocation(val id: Int, val name: String, val hours: String? = "", val description: String? = "")
data class MetaResponse(
    val categories: List<Category> = emptyList(),
    val locations: List<SchoolLocation> = emptyList(),
    val storageLocations: List<StorageLocation> = emptyList()
)

data class Report(
    val id: Int,
    val userId: Int = 0,
    val reporterName: String = "",
    val categoryId: Int = 0,
    val category: String = "Lainnya",
    val locationId: Int = 0,
    val location: String = "Lokasi tidak diketahui",
    val storageId: Int? = null,
    val storage: String? = null,
    val type: String,
    val itemName: String,
    val description: String,
    val incidentDate: String = "",
    val incidentTime: String = "",
    val photoUrl: String = "",
    val status: String = "pending",
    val expiresAt: String? = null,
    val createdAt: String = "",
    val verificationQuestion: String? = null
)
data class ReportsResponse(val reports: List<Report> = emptyList())
data class ReportResponse(val report: Report)

data class MatchItem(val lostReport: Report, val foundReport: Report, val score: Int)
data class MatchesResponse(val matches: List<MatchItem> = emptyList())

data class Claim(
    val id: Int,
    val reportId: Int,
    val itemName: String,
    val photoUrl: String = "",
    val claimantName: String = "",
    val claimantEmail: String? = null,
    val claimDetails: String = "",
    val answerMatch: Boolean? = null,
    val status: String = "pending",
    val adminNote: String = "",
    val createdAt: String = ""
)
data class ClaimsResponse(val claims: List<Claim> = emptyList())

data class Schedule(
    val id: Int,
    val claimId: Int,
    val reportId: Int,
    val itemName: String,
    val claimantName: String = "",
    val storageId: Int,
    val storage: String,
    val pickupAt: String,
    val status: String
)
data class SchedulesResponse(val schedules: List<Schedule> = emptyList())

data class Notice(
    val id: Int,
    val message: String,
    val reportId: Int? = null,
    val isRead: Boolean = false,
    val createdAt: String = ""
)
data class NoticesResponse(val notifications: List<Notice> = emptyList())

data class CategoryCount(val name: String, val total: Int)
data class ReportStatusCount(val type: String, val status: String, val total: Int)
data class AdminStats(
    val total: Int = 0,
    val pending: Int = 0,
    val claims: Int = 0,
    val returned: Int = 0,
    val reports: List<ReportStatusCount> = emptyList(),
    val byCategory: List<CategoryCount> = emptyList(),
    val byLocation: List<CategoryCount> = emptyList()
)

data class AdminUser(
    val id: Int,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String,
    val active: Boolean,
    @SerializedName("createdAt") val createdAt: String? = null
)
data class AdminUsersResponse(val users: List<AdminUser> = emptyList())

data class RegisteredItem(
    val id: Int,
    val name: String,
    val description: String = "",
    val categoryId: Int,
    val category: String,
    val qrCode: String,
    val createdAt: String = ""
)
data class RegisteredItemsResponse(val items: List<RegisteredItem> = emptyList())
