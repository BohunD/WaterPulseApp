/*
package com.waterpulse.app.domain.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.waterpulse.app.data.db.records.RecordDao
import com.waterpulse.app.data.db.records.RecordEntity
import com.waterpulse.app.presentation.widget.AppWidget
import kotlinx.coroutines.flow.Flow

class WidgetRepository(
    private val recordDao: RecordDao
) {
    fun getAllRecordsFlow(): Flow<List<RecordEntity>> {
        return recordDao.observeAllRecords()
    }
    suspend fun updateAllWidgets(context: Context) {
        AppWidget.updateAll(context)
    }
}*/
