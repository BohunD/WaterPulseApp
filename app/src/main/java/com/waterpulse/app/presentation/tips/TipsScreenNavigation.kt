package com.waterpulse.app.presentation.tips

import android.util.Base64
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.waterpulse.app.presentation.homeScreen.views.TipsCollectionItem
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val TIPS_SCREEN_ROUTE = "tips_screen"
const val ARG_TIPS_ITEM = "tips_item"

fun NavController.navigateToTipsScreen(tipsCollectionItem: TipsCollectionItem) {
    val json = Gson().toJson(tipsCollectionItem)
    val encodedJson = Base64.encodeToString(json.toByteArray(), Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    navigate("$TIPS_SCREEN_ROUTE/$encodedJson")
}

fun NavGraphBuilder.tipsScreen(
    mainActivityViewModel: MainActivityViewModel,
    onHide: () -> Unit,
) {
    composable(
        route = "$TIPS_SCREEN_ROUTE/{$ARG_TIPS_ITEM}",
        arguments = listOf(navArgument(ARG_TIPS_ITEM) { type = NavType.StringType })
    ) { backStackEntry ->
        val encodedJson = backStackEntry.arguments?.getString(ARG_TIPS_ITEM) ?: ""
        val json = String(Base64.decode(encodedJson, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
        val tipsCollectionItem = Gson().fromJson(json, TipsCollectionItem::class.java)

        TipsScreen(mainActivityViewModel, tipsCollectionItem) {
            onHide()
        }
    }
}