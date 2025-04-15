package com.waterpulse.app.presentation.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.mainActivity.MainActivity
import com.waterpulse.app.presentation.util.UnitConverter
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

private const val OZ = "Oz"

private const val ML = "mL"

object AppWidget : GlanceAppWidget() {

    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val allRecordsFlow = MutableStateFlow<List<Record>?>(emptyList())
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val filter = IntentFilter(UPDATE_ACTION)
        LocalBroadcastManager.getInstance(context).registerReceiver(updateReceiver, filter)
        provideContent {
            Content(context)
        }


    }

    const val UPDATE_ACTION = "com.waterpulse.app.WIDGET_UPDATE"

    val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (intent?.action == UPDATE_ACTION) {
                widgetScope.launch {
                    try {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            AppWidgetEntryPoint::class.java
                        )
                        val databaseRepository = entryPoint.databaseRepository()
                        allRecordsFlow.value = databaseRepository.getAllRecords() ?: emptyList()
                        updateAll(context)
                    } catch (e: Exception) {
                        Log.e("WIDGET_ERROR", e.message.toString())
                    }
                }
            }
        }
    }

    @Composable
    private fun Content(context: Context) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppWidgetEntryPoint::class.java
        )

        var userInfo by remember { mutableStateOf<User?>(null) }
        val databaseRepository = entryPoint.databaseRepository()
        val sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        LaunchedEffect(Unit) {
            userInfo = databaseRepository.getUser()
            allRecordsFlow.value = databaseRepository.getAllRecords()
        }
        var waterAddedTrigger by remember { mutableIntStateOf(0) }

        LaunchedEffect(waterAddedTrigger) {
            if (waterAddedTrigger > 0) {
                val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val formattedDateTime = LocalDateTime.now().format(dateTimeFormatter)
                databaseRepository.addRecord(
                    Record(
                        volume = 150,
                        dateTime = formattedDateTime
                    )
                )
                allRecordsFlow.value = databaseRepository.getAllRecords()
            }
        }
        val waterMetricsName = userInfo?.waterMeasure
        val isProUser = userInfo?.subscriptionType == SubscriptionType.PAID
        val allRecords = allRecordsFlow.collectAsState().value

        val today = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        var dailyGoal = userInfo?.dailyGoal
        val todayRecords = allRecords?.filter { record ->
            try {
                val recordDate = LocalDateTime.parse(record.dateTime, formatter)
                recordDate.year == today.year &&
                        recordDate.month == today.month &&
                        recordDate.dayOfMonth == today.dayOfMonth
            } catch (e: Exception) {
                false
            }
        }?.sortedByDescending { record ->
            LocalDateTime.parse(record.dateTime, formatter)
        }
        var currentIntake = todayRecords?.sumOf { it.volume } ?: 0
        if (waterMetricsName == WaterMeasure.OUNCES.name) {
            dailyGoal = dailyGoal?.let { UnitConverter.millilitersToOunces(it) }
            currentIntake = UnitConverter.millilitersToOunces(currentIntake)
        }
        val percentage = if (dailyGoal != null && dailyGoal > 0) {
            (currentIntake.toFloat() / dailyGoal.toFloat()) * 100
        } else {
            0f
        }
        val waterMeasureText = if (waterMetricsName == WaterMeasure.OUNCES.name) OZ else ML
        val defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()
        WidgetContent(percentage,
            currentIntake,
            dailyGoal ?: 0,
            waterMeasureText,
            defaultVolume,
            todayRecords,
            isProUser,
            onWaterAdded = { waterAddedTrigger++ })

    }

    @Composable
    private fun WidgetContent(
        percentage: Float,
        currentIntake: Int,
        dailyGoal: Int,
        waterMeasureText: String,
        defaultVolume: Int,
        todayRecords: List<Record>?,
        isProUser: Boolean,
        onWaterAdded: () -> Unit,
    ) {
        val intakeTimeColor = ColorProvider(day = Color(0xFF898C8E), night = Color(0xFF898C8E))
        val intakeVolumeColor = ColorProvider(day = Color(0xCC000000), night = Color(0xFFFFFFFF))
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")


        val intakeTotalColor = ColorProvider(day = Color(0xCC000000), night = Color(0xCCFFFFFF))

        val dividerColor = ColorProvider(day = Color(0x1A000000), night = Color(0x1AFFFFFF))
        val mlLeft = if (dailyGoal > currentIntake) dailyGoal - currentIntake else 0

        ///
        val lastRecords = if (todayRecords != null) {
            if (todayRecords.size <= 3) todayRecords else todayRecords.sortedByDescending { it.dateTime }
                .subList(0, 3)
        } else listOf()


        Row(
            modifier = GlanceModifier.fillMaxWidth().height(212.dp)
                .background(ImageProvider(R.drawable.widget_horizontal_bg)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val intakesNum = lastRecords.size
            Box {
                Column(
                    modifier = GlanceModifier.padding(
                        start = 28.dp,
                        top = 11.dp,
                        bottom = 11.dp
                    )
                ) {
                    Box(
                        GlanceModifier.height((intakesNum * 24 + intakesNum * 10).dp)
                            .width(1.dp)
                            .background(R.color.ThemeRelatedContent10)
                    ) {}

                }


                Column(modifier = GlanceModifier.padding(start = 16.dp).height(180.dp)) {

                    for (i in 0..<intakesNum) {

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_drop_widget),
                                contentDescription = null,
                                modifier = GlanceModifier.size(26.dp)
                            )
                            Spacer(GlanceModifier.width(8.dp))
                            val recordDateTime =
                                LocalDateTime.parse(lastRecords[i].dateTime, formatter)
                            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                            Column {
                                Text(
                                    text = recordDateTime.format(timeFormatter),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = intakeTimeColor,
                                    )
                                )
                                val intake =
                                    if (waterMeasureText == ML) lastRecords[i].volume
                                    else UnitConverter.millilitersToOunces(
                                        lastRecords[i].volume
                                    )
                                Text(
                                    text = "+$intake $waterMeasureText",
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = intakeVolumeColor,
                                    )
                                )
                            }
                        }
                        Spacer(GlanceModifier.height(8.dp))

                    }


                    Spacer(GlanceModifier.defaultWeight())


                    Row {
                        Column {
                            Text(
                                text = "Left for today",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = ColorProvider(
                                        day = Color(0x80000000),
                                        night = Color(0x80FFFFFF)
                                    ),
                                )
                            )
                            Text(
                                text = "$mlLeft $waterMeasureText",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = intakeTotalColor,
                                )
                            )
                        }
                        Spacer(GlanceModifier.width(20.dp))
                        val defaultIntake =
                            if (waterMeasureText == ML) defaultVolume
                            else UnitConverter.millilitersToOunces(
                                defaultVolume
                            )
                        Text(
                            text = if (isProUser) "+$defaultIntake $waterMeasureText" else "Open",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = androidx.glance.unit.ColorProvider(Color(0xFFFFFFFF)),
                            ),
                            modifier = GlanceModifier.background(ImageProvider(R.drawable.rounded_btn_blue_bg_12))
                                .then(
                                if (isProUser) {
                                    GlanceModifier. clickable {
                                        onWaterAdded()
                                        Log.d("WIDGET_CLICKABLE", "")
                                    }
                                } else {
                                        GlanceModifier. clickable(
                                    onClick = actionStartActivity(MainActivity::class.java)
                                        )
                                })
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                        )
                    }

                    // Box(GlanceModifier.height(12.dp)) {}
                }
            }
            Spacer(GlanceModifier.defaultWeight())


            Row {
                CircularProgressBar(
                    progress = percentage,
                    circleRadius = 90f,
                    tickLength = 8f,
                    waterMeasureName = waterMeasureText,
                    currentIntake = currentIntake
                )
                Spacer(GlanceModifier.width(12.dp))
            }


        }

    }

    ///
    /*Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(onClick = actionStartActivity(MainActivity::class.java))
            .background(backgroundColor)
            .padding(top = 20.dp, bottom = 20.dp, end = 30.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier.padding(start = 20.dp)
            ) {
                Image(
                    provider = ImageProvider(getProgressImage(percentage)),
                    contentDescription = null,
                    modifier = GlanceModifier.height(90.dp)
                )

                Text(
                    text = "${percentage.toInt()}%",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = androidx.glance.unit.ColorProvider(Color.White),

                        )
                )
            }
            Spacer(GlanceModifier.width(18.dp))
            Column(modifier = GlanceModifier) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your today’s water\nintake progress:",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                        )
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    Column(modifier = GlanceModifier, horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$currentIntake $waterMeasureText",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textColor,
                            )
                        )
                        Text(
                            text = "/$dailyGoal $waterMeasureText",
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = androidx.glance.unit.ColorProvider(Color(0xFF808080)),
                            )
                        )
                    }
                }
                Spacer(GlanceModifier.height(8.dp))
                Box(GlanceModifier.fillMaxWidth().height(1.dp).background(dividerColor)) {}
                Spacer(GlanceModifier.height(8.dp))
                Row(
                    GlanceModifier.background(ImageProvider(R.drawable.widget_blue_bg))
                        .padding(6.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$mlLeft $waterMeasureText left",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                        )
                    )
                    Spacer(GlanceModifier.width(12.dp))
                    Image(
                        provider = ImageProvider(R.drawable.ic_water_glass),
                        contentDescription = null,
                        modifier = GlanceModifier.height(14.dp)
                    )
                    Spacer(GlanceModifier.width(6.dp))

                    Text(
                        text = "~ $glassesLeft ",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                        )
                    )

                    Text(
                        text = "glass of water",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = androidx.glance.unit.ColorProvider(Color(0xFF808080)),
                        )
                    )
                }
            }


        }
        Spacer(GlanceModifier.height(16.dp))
        Row(
            GlanceModifier.fillMaxWidth().padding(start = 28.dp)
        ) {
            Box(
                GlanceModifier.fillMaxWidth()
                    .background(ImageProvider(R.drawable.rounded_btn_blue_bg_8))
                    .clickable {
                        onWaterAdded()
                        Log.d("WIDGET_CLICKABLE", "")
                    }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ Add water intake",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = androidx.glance.unit.ColorProvider(Color.White),
                        textAlign = TextAlign.Center
                    ),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
        }
    }*/


}

class ContentWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = AppWidget

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        LocalBroadcastManager.getInstance(context).unregisterReceiver(AppWidget.updateReceiver)
    }
}

/*

class AddWaterActionCallback : ActionCallback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppWidgetEntryPoint::class.java
        )
        val databaseRepository = entryPoint.databaseRepository()
        val sharedPrefs = entryPoint.sharedPreferencesRepository()

        val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val formattedDateTime = LocalDateTime.now().format(dateTimeFormatter)

        scope.launch {
            withContext(Dispatchers.IO) {
                */
/*databaseRepository.addRecord(
                    Record(
                        volume = sharedPrefs.getDefaultWaterVolume(),
                        dateTime = formattedDateTime
                    )
                )*//*

            }
            AppWidget.onDelete(context, glanceId)
            //AppWidget.compose(context,glanceId)
            //AppWidget.update(context, glanceId)
        }
    }
}*/


@Composable
fun CircularProgressBar(
    progress: Float, // Value between 0 and 100
    waterMeasureName: String,
    currentIntake: Int,
    totalTicks: Int = 40,
    tickLength: Float = 6f,
    tickWidth: Float = 1f,
    circleRadius: Float,
) {
    val intakeTotalColor = ColorProvider(day = Color(0xCC000000), night = Color(0xCCFFFFFF))

    val bitmap = createProgressBitmap(
        progress = progress,
        totalTicks = totalTicks,
        tickLength = tickLength,
        tickWidth = tickWidth,
        circleRadius = circleRadius,

        )

    Column {
        Box(GlanceModifier.height(12.dp)) {}
        Box(
            modifier = GlanceModifier.background(ImageProvider(R.drawable.widget_progress_bg))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = null,
                modifier = GlanceModifier.size((circleRadius * 2).dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    provider = ImageProvider(R.drawable.ic_logo_smile), contentDescription = null,
                    modifier = GlanceModifier.size(31.dp)
                )
                Text(
                    text = "$currentIntake",
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Medium,
                        color = intakeTotalColor,
                    )
                )
                Text(
                    text = "$waterMeasureName Drank",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = intakeTotalColor,
                    )
                )
                Spacer(GlanceModifier.height(5.dp))
                Text(
                    text = "${progress.toInt()}%",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = ColorProvider(day = Color(0x80000000), night = Color(0x80FFFFFF))
                    )
                )
            }

        }
        Box(GlanceModifier.height(12.dp)) {}

    }
}

private fun createProgressBitmap(
    progress: Float,
    totalTicks: Int,
    tickLength: Float,
    tickWidth: Float,
    circleRadius: Float,
): Bitmap {
    val density = Resources.getSystem().displayMetrics.density
    val scaleFactor = density
    val bitmapSize = (circleRadius * 2 * scaleFactor).toInt()

    val backgroundTickColor = android.graphics.Color.rgb(225, 225, 225)
    val progressTickColor = android.graphics.Color.rgb(50, 146, 255)
    val bitmap = Bitmap.createBitmap(
        bitmapSize,
        bitmapSize,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    canvas.scale(scaleFactor, scaleFactor)

    val paint = Paint().apply {
        strokeWidth = tickWidth
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
        isDither = true
        isFilterBitmap = true
    }

    val centerX = circleRadius
    val centerY = circleRadius
    val angleStep = 360f / totalTicks
    val filledTicks = (progress / 100f * totalTicks).toInt().coerceIn(0, totalTicks)

    repeat(totalTicks) { index ->
        val angle = index * angleStep - 90 // Start from top
        val isFilled = index < filledTicks
        paint.color = if (isFilled) progressTickColor else backgroundTickColor

        val radians = Math.toRadians(angle.toDouble()).toFloat()
        val startX = centerX + (circleRadius - tickLength) * cos(radians)
        val startY = centerY + (circleRadius - tickLength) * sin(radians)
        val endX = centerX + circleRadius * cos(radians)
        val endY = centerY + circleRadius * sin(radians)

        canvas.drawLine(startX, startY, endX, endY, paint)
    }

    return bitmap
}