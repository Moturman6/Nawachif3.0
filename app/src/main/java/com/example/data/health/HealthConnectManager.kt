package com.example.data.health

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CancellationException

enum class HealthConnectAvailability {
    AVAILABLE,
    NOT_INSTALLED_OR_UPDATE_REQUIRED,
    NOT_SUPPORTED
}

data class HealthConnectSnapshot(
    val availability: HealthConnectAvailability = HealthConnectAvailability.NOT_SUPPORTED,
    val hasPermissions: Boolean = false,
    val stepsToday: Long? = null,
    val activeCaloriesToday: Int? = null,
    val exerciseMinutesToday: Int? = null,
    val lastSyncedEpochMs: Long? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

object HealthConnectManager {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    )

    fun getAvailability(context: Context): HealthConnectAvailability {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return HealthConnectAvailability.NOT_SUPPORTED
        }
        return when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.NOT_INSTALLED_OR_UPDATE_REQUIRED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    suspend fun readTodayActivity(context: Context): HealthConnectSnapshot {
        val availability = getAvailability(context)
        if (availability != HealthConnectAvailability.AVAILABLE || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return HealthConnectSnapshot(availability = availability, hasPermissions = false)
        }
        return readTodayActivityP(context, availability)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private suspend fun readTodayActivityP(
        context: Context,
        availability: HealthConnectAvailability
    ): HealthConnectSnapshot {
        return try {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val hasPerms = granted.containsAll(requiredPermissions) ||
                granted.contains(HealthPermission.getReadPermission(StepsRecord::class))
            if (!hasPerms) {
                return HealthConnectSnapshot(
                    availability = availability,
                    hasPermissions = false
                )
            }

            val zone = ZoneId.systemDefault()
            val startOfDay = LocalDate.now(zone).atStartOfDay(zone).toInstant()
            val now = Instant.now()
            val timeRange = TimeRangeFilter.between(startOfDay, now)

            val aggregateResult = client.aggregate(
                AggregateRequest(
                    metrics = setOf(
                        StepsRecord.COUNT_TOTAL,
                        ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL,
                        TotalCaloriesBurnedRecord.ENERGY_TOTAL
                    ),
                    timeRangeFilter = timeRange
                )
            )
            val steps = aggregateResult[StepsRecord.COUNT_TOTAL]
            val activeCal = aggregateResult[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories?.toInt()
                ?: aggregateResult[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories?.toInt()

            val exercises = client.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = timeRange
                )
            ).records
            val exerciseMins = if (exercises.isEmpty()) null else {
                exercises.sumOf { session ->
                    Duration.between(session.startTime, session.endTime).toMinutes().coerceAtLeast(0L)
                }.toInt()
            }

            HealthConnectSnapshot(
                availability = availability,
                hasPermissions = true,
                stepsToday = steps,
                activeCaloriesToday = activeCal,
                exerciseMinutesToday = exerciseMins,
                lastSyncedEpochMs = System.currentTimeMillis()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            HealthConnectSnapshot(
                availability = availability,
                hasPermissions = false,
                errorMessage = e.localizedMessage
            )
        }
    }
}
