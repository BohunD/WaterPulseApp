package com.waterpulse.app.presentation.onboarding.util

import android.content.Context
import android.content.res.Resources
import com.waterpulse.app.R


data class OnboardingPagerItem(
    val imageId: Int,
    val headerText: String,
    val bodyText: String,
)

object Constants {
    fun getOnboardingItems(context: Context): List<OnboardingPagerItem>{
        return listOf(
            OnboardingPagerItem(
                R.drawable.onboarding_1,
                context.getString(R.string.water_pulse),
                context.getString(R.string.welcome_aboard_with_waterpulse_tracking_your_water_intake_has_never_been_easier_let_s_hydrate_smart)
            ),
            OnboardingPagerItem(
                R.drawable.onboarding_2,
                context.getString(R.string.water_tracking),
                context.getString(R.string.keep_your_hydration_on_point_with_our_easy_to_use_tracking_features)
            ),
            OnboardingPagerItem(
                R.drawable.onboarding_3,
                context.getString(R.string.set_reminder),
                context.getString(R.string.set_reminders_to_hydrate_regularly_and_keep_your_body_happy_and_healthy)
            ),
            OnboardingPagerItem(
                R.drawable.onboarding_4,
                context.getString(R.string.rich_your_goals),
                context.getString(R.string.set_your_hydration_goals_and_achieve_them_with_our_supportive_features_you_got_this)
            ),
            OnboardingPagerItem(
                R.drawable.onboarding_5,
                context.getString(R.string.become_pro),
                context.getString(R.string.upgrade_to_pro_for_advanced_features_and_deeper_hydration_insights_go_pro)
            ),

            )
    }
}