package com.waterpulse.app.presentation.util

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.waterpulse.app.domain.models.TipInfo

fun convertJsonToTipInfoList(json:String): List<TipInfo>{
    val type = object : TypeToken<List<TipInfo>>() {}.type
    val result: List<TipInfo> = Gson().fromJson(json, type) ?: emptyList()
    Log.e("JSON_", result.toString())
    return  result
}
