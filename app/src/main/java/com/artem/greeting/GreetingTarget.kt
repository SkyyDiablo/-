package com.artem.greeting

import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import com.kieronquinn.app.smartspacer.sdk.model.SmartspaceAction
import com.kieronquinn.app.smartspacer.sdk.model.SmartspaceTarget
import com.kieronquinn.app.smartspacer.sdk.provider.SmartspacerTargetProvider
import java.time.LocalDate

class GreetingTarget : SmartspacerTargetProvider() {
    override fun getSmartspaceTargets(smartspacerId: String): List<SmartspaceTarget> {
        val context = provideContext()
        val today = LocalDate.now()
        val (title, subtitle) = AppData.greeting(context, today)
        val componentName = ComponentName(context, GreetingTarget::class.java)
        val settingsIntent = Intent(context, SettingsActivity::class.java)
        val result = mutableListOf<SmartspaceTarget>()

        val greetingAction = SmartspaceAction(
            id = "artem_greeting_$smartspacerId",
            icon = Icon.createWithResource(context, android.R.drawable.ic_menu_today),
            title = title,
            subtitle = subtitle,
            intent = settingsIntent
        )
        result += SmartspaceTarget(
            smartspaceTargetId = "artem_greeting_$smartspacerId",
            headerAction = greetingAction,
            baseAction = greetingAction,
            featureType = SmartspaceTarget.FEATURE_UNDEFINED,
            componentName = componentName
        )

        HistoryFacts.forDate(today)?.let { fact ->
            val historicalAction = SmartspaceAction(
                id = "artem_history_${today}_$smartspacerId",
                icon = Icon.createWithResource(context, android.R.drawable.ic_menu_info_details),
                title = "Интересный факт · ${fact.category}",
                subtitle = "${fact.title}: ${fact.body}",
                intent = settingsIntent
            )
            result += SmartspaceTarget(
                smartspaceTargetId = "artem_history_${today}_$smartspacerId",
                headerAction = historicalAction,
                baseAction = historicalAction,
                featureType = SmartspaceTarget.FEATURE_UNDEFINED,
                componentName = componentName
            )
        }

        return result
    }

    override fun getConfig(smartspacerId: String?): Config = Config(
        label = "Artem Greeting",
        description = "Приветствия, погода, праздники и исторические факты для Артёма",
        icon = Icon.createWithResource(provideContext(), android.R.drawable.ic_menu_my_calendar),
        configActivity = Intent(provideContext(), SettingsActivity::class.java),
        refreshPeriodMinutes = 60
    )

    override fun onDismiss(smartspacerId: String, targetId: String): Boolean = false
}
