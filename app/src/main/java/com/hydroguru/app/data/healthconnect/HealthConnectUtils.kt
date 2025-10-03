package com.hydroguru.app.data.healthconnect

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Volume
import com.hydroguru.app.domain.models.DataRecord
import com.hydroguru.app.domain.models.HealthConnectDataType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.TimeZone
import kotlin.random.Random


object HealthConnectUtils {
    private var healthConnectClient: HealthConnectClient? = null
    val PERMISSIONS = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(HydrationRecord::class),
        HealthPermission.getWritePermission(HydrationRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
    )
    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")


    fun checkForHealthConnectInstalled(context: Context): Int {
        val availabilityStatus =
            HealthConnectClient.getSdkStatus(context, "com.google.android.apps.healthdata")
        when (availabilityStatus) {
            HealthConnectClient.SDK_UNAVAILABLE -> {
            }

            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
            }

            HealthConnectClient.SDK_AVAILABLE -> {
                Log.d("TOTAL_STEPS_SDK_AVAILABLE", "SDK_AVAILABLE")
                healthConnectClient = HealthConnectClient.getOrCreate(context)
            }
        }
        return availabilityStatus
    }

    suspend fun deleteHydrationById(recordId: String, clientRecordId: String) {
        healthConnectClient?.deleteRecords(
            recordType = HydrationRecord::class,
            recordIdsList = listOf(recordId),
            clientRecordIdsList = listOf(clientRecordId)
        )
    }

    suspend fun checkPermissions(): Boolean {
        val granted = healthConnectClient?.permissionController?.getGrantedPermissions()
        if (granted != null) {
            return granted.containsAll(PERMISSIONS)
        }
        return false
    }


    suspend fun readStepsForInterval(interval: Long): List<DataRecord> {
        val startTime: ZonedDateTime =
            LocalDate.now().atStartOfDay(ZoneId.systemDefault()).minusDays(interval - 1)

        val endTime: ZonedDateTime =
            LocalDateTime.now().atZone(TimeZone.getDefault().toZoneId())

        Log.d("TOTAL_STEPS_TIME", "startTime: $startTime, endTime: $endTime")

        val response = healthConnectClient?.readRecords(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(
                    startTime.toInstant(),
                    endTime.toInstant()
                )
            )
        )?.records ?: emptyList()

        Log.d("TOTAL_STEPS_RESPONSE", response.toString())

        val stepsByDay: Map<LocalDate, Long> = response
            .groupBy { it.startTime.atZone(ZoneId.systemDefault()).toLocalDate() }
            .mapValues { entry ->
                entry.value.sumOf { it.count.toLong() }
            }

        val stepsData = mutableListOf<DataRecord>()

        var trackDate = startTime.toLocalDate()
        val endDate = endTime.toLocalDate()

        while (!trackDate.isAfter(endDate)) {
            val steps = stepsByDay[trackDate] ?: 0L

            stepsData.add(
                DataRecord(
                    metricValue = steps.toString(),
                    healthConnectDataType = HealthConnectDataType.STEPS,
                    fromDatetime = trackDate.atStartOfDay(ZoneId.systemDefault())
                        .format(dateTimeFormatter),
                    toDatetime = trackDate.atTime(LocalTime.MAX)
                        .atZone(ZoneId.systemDefault())
                        .format(dateTimeFormatter)
                )
            )

            trackDate = trackDate.plusDays(1)

        }

        return stepsData
    }


    suspend fun readDistanceForInterval(interval: Long): List<DataRecord> {
        val startTime: ZonedDateTime =
            LocalDate.now().atStartOfDay(ZoneId.systemDefault()).minusDays(interval - 1)

        val endTime = LocalDateTime.now().atZone(TimeZone.getDefault().toZoneId())
        val response =
            healthConnectClient?.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(DistanceRecord.DISTANCE_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(
                        startTime.toLocalDate().atStartOfDay(),
                        endTime.toLocalDateTime()
                    ),
                    timeRangeSlicer = Period.ofDays(1)
                )
            )
        if (response != null) {
            val distanceData = mutableListOf<DataRecord>()
            response.sortedBy { it.startTime }
            var trackTime = startTime.toLocalDate().atStartOfDay()
            for (dailyResult in response) {
                if (dailyResult.startTime.isAfter(trackTime)) {
                    while (trackTime.isBefore(dailyResult.startTime)) {
                        distanceData.add(
                            DataRecord(
                                metricValue = "0",
                                healthConnectDataType = HealthConnectDataType.DISTANCE,
                                toDatetime = trackTime.toLocalDate().atTime(LocalTime.MAX)
                                    .atZone(ZoneId.systemDefault()).format(dateTimeFormatter),
                                fromDatetime = if (trackTime.toLocalDate()
                                        .isEqual(startTime.toLocalDate())
                                ) startTime.format(dateTimeFormatter) else trackTime.atZone(ZoneId.systemDefault())
                                    .format(dateTimeFormatter)
                            )
                        )
                        trackTime = trackTime.plusDays(1).toLocalDate().atStartOfDay()
                    }
                }
                val totaldistance = dailyResult.result[DistanceRecord.DISTANCE_TOTAL]?.inMiles
                distanceData.add(
                    DataRecord(
                        metricValue = (totaldistance ?: 0).toString(),
                        healthConnectDataType = HealthConnectDataType.DISTANCE,
                        toDatetime = dailyResult.endTime.atZone(ZoneId.systemDefault())
                            .minusSeconds(1)
                            .format(dateTimeFormatter),
                        fromDatetime = if (dailyResult.startTime.toLocalDate()
                                .isEqual(startTime.toLocalDate())
                        ) startTime.format(
                            dateTimeFormatter
                        ) else dailyResult.startTime.atZone(ZoneId.systemDefault())
                            .format(dateTimeFormatter)
                    )
                )
                trackTime = dailyResult.endTime
            }
            while (trackTime.isBefore(endTime.toLocalDateTime()) && Duration.between(
                    trackTime,
                    endTime
                ).toMinutes() > 1
            ) {
                distanceData.add(
                    DataRecord(
                        metricValue = "0",
                        healthConnectDataType = HealthConnectDataType.DISTANCE,
                        toDatetime = if (trackTime.toLocalDate()
                                .isEqual(endTime.toLocalDate())
                        )
                            endTime.format(dateTimeFormatter)
                        else trackTime.toLocalDate().atTime(LocalTime.MAX)
                            .atZone(ZoneId.systemDefault()).format(dateTimeFormatter),
                        fromDatetime = if (trackTime.toLocalDate()
                                .isEqual(startTime.toLocalDate())
                        )
                            startTime.format(dateTimeFormatter)
                        else trackTime.atZone(ZoneId.systemDefault()).format(dateTimeFormatter)
                    )
                )
                trackTime = trackTime.plusDays(1)
            }
            Log.d("Data", distanceData.toString())
            return distanceData
        }
        return emptyList()
    }

    suspend fun readMinsForInterval(interval: Long): List<DataRecord> {
        val startTime: ZonedDateTime =
            LocalDate.now().atStartOfDay(ZoneId.systemDefault()).minusDays(interval - 1)

        val endTime = LocalDateTime.now().atZone(TimeZone.getDefault().toZoneId())
        val response =
            healthConnectClient?.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(
                        startTime.toLocalDate().atStartOfDay(),
                        endTime.toLocalDateTime()
                    ),
                    timeRangeSlicer = Period.ofDays(1)
                )
            )
        if (response != null) {
            val minutesData = mutableListOf<DataRecord>()
            response.sortedBy { it.startTime }
            var trackTime = startTime.toLocalDate().atStartOfDay()
            for (dailyResult in response) {
                if (dailyResult.startTime.isAfter(trackTime)) {
                    while (trackTime.isBefore(dailyResult.startTime)) {
                        minutesData.add(
                            DataRecord(
                                metricValue = "0",
                                healthConnectDataType = HealthConnectDataType.MINS,
                                toDatetime = trackTime.toLocalDate().atTime(LocalTime.MAX)
                                    .atZone(ZoneId.systemDefault()).format(dateTimeFormatter),
                                fromDatetime = if (trackTime.toLocalDate()
                                        .isEqual(startTime.toLocalDate())
                                ) startTime.format(dateTimeFormatter) else trackTime.atZone(ZoneId.systemDefault())
                                    .format(dateTimeFormatter)
                            )
                        )
                        trackTime = trackTime.plusDays(1).toLocalDate().atStartOfDay()
                    }
                }
                val totalMins =
                    dailyResult.result[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.toMinutes()
                minutesData.add(
                    DataRecord(
                        metricValue = (totalMins ?: 0).toString(),
                        healthConnectDataType = HealthConnectDataType.MINS,
                        toDatetime = dailyResult.endTime.atZone(ZoneId.systemDefault())
                            .minusSeconds(1).format(dateTimeFormatter),
                        fromDatetime = if (dailyResult.startTime.toLocalDate()
                                .isEqual(startTime.toLocalDate())
                        ) startTime.format(
                            dateTimeFormatter
                        ) else dailyResult.startTime.atZone(ZoneId.systemDefault())
                            .format(dateTimeFormatter)
                    )
                )
                trackTime = dailyResult.endTime
            }
            while (trackTime.isBefore(endTime.toLocalDateTime()) && Duration.between(
                    trackTime,
                    endTime
                ).toMinutes() > 1
            ) {
                minutesData.add(
                    DataRecord(
                        metricValue = "0",
                        healthConnectDataType = HealthConnectDataType.MINS,
                        toDatetime = if (trackTime.toLocalDate()
                                .isEqual(endTime.toLocalDate())
                        ) endTime.format(dateTimeFormatter) else trackTime.toLocalDate()
                            .atTime(LocalTime.MAX).atZone(ZoneId.systemDefault())
                            .format(dateTimeFormatter),
                        fromDatetime = if (trackTime.toLocalDate()
                                .isEqual(startTime.toLocalDate())
                        )
                            startTime.format(dateTimeFormatter)
                        else trackTime.atZone(ZoneId.systemDefault()).format(dateTimeFormatter)
                    )
                )
                trackTime = trackTime.plusDays(1)
            }
            Log.d("Data", minutesData.toString())
            return minutesData
        }
        return emptyList()
    }

    suspend fun readSleepSessionsForInterval(interval: Long): List<DataRecord> {
        val startTime: ZonedDateTime =
            LocalDate.now().atStartOfDay(ZoneId.systemDefault()).minusDays(interval - 1)

        val sleepData = mutableListOf<DataRecord>()
        val response =
            healthConnectClient?.readRecords(
                ReadRecordsRequest(
                    SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(
                        startTime.toLocalDateTime(),
                        LocalDateTime.now(ZoneId.systemDefault())
                    )
                )
            )
        if (response != null) {
            if (response.records.isEmpty()) {
                sleepData.add(
                    DataRecord(
                        metricValue = "0",
                        healthConnectDataType = HealthConnectDataType.SLEEP,
                        toDatetime = startTime.plusSeconds(1).format(dateTimeFormatter),
                        fromDatetime = startTime.format(dateTimeFormatter)
                    )
                )
            } else {
                var start = response.records[0].startTime
                var end = response.records[0].endTime

                for (index in 1 until response.records.size) {
                    if (response.records[index].startTime > end) {
                        sleepData.add(
                            DataRecord(
                                metricValue = Duration.between(start, end).toMinutes()
                                    .toString(),
                                healthConnectDataType = HealthConnectDataType.SLEEP,
                                toDatetime = end.atZone(ZoneId.systemDefault())
                                    .format(dateTimeFormatter),
                                fromDatetime = start.atZone(ZoneId.systemDefault())
                                    .format(dateTimeFormatter)
                            )
                        )
                        start = response.records[index].startTime
                        end = response.records[index].endTime
                    } else if (response.records[index].endTime >= end) {
                        end = response.records[index].endTime
                    }
                }
                sleepData.add(
                    DataRecord(
                        metricValue = Duration.between(start, end).toMinutes().toString(),
                        healthConnectDataType = HealthConnectDataType.SLEEP,
                        toDatetime = end.atZone(ZoneId.systemDefault())
                            .format(dateTimeFormatter),
                        fromDatetime = start.atZone(ZoneId.systemDefault())
                            .format(dateTimeFormatter)
                    )
                )

            }
        }

        Log.d("data", sleepData.toString())
        return sleepData
    }

    suspend fun readLastWeight(): DataRecord? {
        val startTime = LocalDate.now()
            .minusDays(30)
            .atStartOfDay(ZoneId.systemDefault())

        val endTime = LocalDateTime.now().atZone(ZoneId.systemDefault())

        val response = healthConnectClient?.readRecords(
            ReadRecordsRequest(
                recordType = WeightRecord::class,
                timeRangeFilter = TimeRangeFilter.between(
                    startTime.toInstant(),
                    endTime.toInstant()
                )
            )
        )?.records ?: emptyList()

        val lastWeight = response.maxByOrNull { it.time }

        return lastWeight?.let {
            DataRecord(
                metricValue = it.weight.inKilograms.toString(),
                healthConnectDataType = HealthConnectDataType.WEIGHT,
                fromDatetime = it.time.atZone(ZoneId.systemDefault())
                    .format(dateTimeFormatter),
                toDatetime = it.time.atZone(ZoneId.systemDefault())
                    .format(dateTimeFormatter)
            )
        }
    }

    suspend fun readLastSleep(): DataRecord? {
        val startTime = LocalDate.now()
            .minusDays(7)
            .atStartOfDay(ZoneId.systemDefault())

        val now = LocalDateTime.now().atZone(ZoneId.systemDefault())

        val response = healthConnectClient?.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(
                    startTime.toLocalDateTime(),
                    now.toLocalDateTime()
                )
            )
        )?.records ?: emptyList()

        val lastSleep = response.maxByOrNull { it.endTime }

        return lastSleep?.let {
            val durationMinutes = Duration.between(it.startTime, it.endTime).toMinutes()
            DataRecord(
                metricValue = durationMinutes.toString(),
                healthConnectDataType = HealthConnectDataType.SLEEP,
                fromDatetime = it.startTime.atZone(ZoneId.systemDefault())
                    .format(dateTimeFormatter),
                toDatetime = it.endTime.atZone(ZoneId.systemDefault()).format(dateTimeFormatter)
            )
        }
    }


    suspend fun readActiveMinutesToday(): DataRecord {
        val todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault())
        val now = LocalDateTime.now().atZone(ZoneId.systemDefault())

        val response = healthConnectClient?.aggregateGroupByPeriod(
            AggregateGroupByPeriodRequest(
                metrics = setOf(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(
                    todayStart.toLocalDateTime(),
                    now.toLocalDateTime()
                ),
                timeRangeSlicer = Period.ofDays(1)
            )
        ) ?: emptyList()

        val totalMinutes = response.firstOrNull()?.result
            ?.get(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL)
            ?.toMinutes() ?: 0

        return DataRecord(
            metricValue = totalMinutes.toString(),
            healthConnectDataType = HealthConnectDataType.MINS,
            fromDatetime = todayStart.format(dateTimeFormatter),
            toDatetime = now.format(dateTimeFormatter)
        )
    }


    suspend fun readCurrentHydration(): DataRecord {
        val todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault())
        val now = LocalDateTime.now().atZone(ZoneId.systemDefault())

        val response = healthConnectClient?.readRecords(
            ReadRecordsRequest(
                recordType = HydrationRecord::class,
                timeRangeFilter = TimeRangeFilter.between(todayStart.toInstant(), now.toInstant())
            )
        )?.records ?: emptyList()

        Log.d("READ_HYDRATION", "response: ${response.sumOf { it.volume.inLiters }}")

        val totalLiters = response.sumOf { it.volume.inLiters }

        return DataRecord(
            metricValue = totalLiters.toString(),
            healthConnectDataType = HealthConnectDataType.HYDRATION,
            fromDatetime = todayStart.format(dateTimeFormatter),
            toDatetime = now.format(dateTimeFormatter)
        )
    }

    suspend fun enableHealthConnect(context: Context): Boolean {
        val status = checkForHealthConnectInstalled(context)
        if (status != HealthConnectClient.SDK_AVAILABLE) return false

        val granted = healthConnectClient?.permissionController?.getGrantedPermissions() ?: emptySet()
        if (!granted.containsAll(PERMISSIONS)) {
            Log.d("HealthConnect", "Permissions not granted, must request from UI")
            return false
        }
        return true
    }

    suspend fun disableHealthConnect() {
        try {
            healthConnectClient?.permissionController?.revokeAllPermissions()
            Log.d("HealthConnect", "Permissions revoked, HealthConnect disabled")
        } catch (e: Exception) {
            Log.e("HealthConnect", "Failed to revoke permissions", e)
        } finally {
            healthConnectClient = null
        }
    }

    fun isHealthConnectEnabled(): Boolean {
        return healthConnectClient != null
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    suspend fun writeHydration(liters: Double, clientRecordId: String): String? {
        val now = LocalDateTime.now()
        val zoneOffset = ZoneOffset.systemDefault().rules.getOffset(now)

        val start = now.toInstant(zoneOffset)
        val end = now.plusSeconds(1).toInstant(zoneOffset)

        val record = HydrationRecord(
            startTime = start,
            startZoneOffset = zoneOffset,
            endTime = end,
            endZoneOffset = zoneOffset,
            volume = Volume.liters(liters),
            metadata = androidx.health.connect.client.records.metadata.Metadata(clientRecordId = clientRecordId)
        )

        val response = healthConnectClient?.insertRecords(listOf(record))

        val insertedId = response?.recordIdsList?.firstOrNull()

        Log.d("WRITE", "Inserted hydration recordId = $insertedId")

        return insertedId
    }


    suspend fun readActiveCaloriesToday(): DataRecord {
        val todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault())
        val now = LocalDateTime.now().atZone(ZoneId.systemDefault())

        val response = healthConnectClient?.readRecords(
            ReadRecordsRequest(
                recordType = ActiveCaloriesBurnedRecord::class,
                timeRangeFilter = TimeRangeFilter.between(todayStart.toInstant(), now.toInstant())
            )
        )?.records ?: emptyList()

        val totalCalories = response.sumOf { it.energy.inCalories }

        return DataRecord(
            metricValue = totalCalories.toString(),
            healthConnectDataType = HealthConnectDataType.ACTIVE_CALORIES,
            fromDatetime = todayStart.format(dateTimeFormatter),
            toDatetime = now.format(dateTimeFormatter)
        )
    }

}

suspend fun loadData(id: Int): String{
    delay(200)
    if (Random.nextBoolean()) {
        throw RuntimeException("Failed to load id: $id")
    }
    return "Id: $id"
}

suspend fun fetchAll(ids: List<Int>): List<String> = coroutineScope {
    ids.map { id->
        async {
            try {
            loadData(id)
            }catch (e:Exception){
                e.message.toString()
            }
        }
    }.awaitAll()
}


fun main() = runBlocking{
    val ids = listOf(1, 2, 3, 4, 5)
    val result = fetchAll(ids)
    println(result)
}