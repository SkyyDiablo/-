package com.artem.greeting

import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon as AndroidIcon
import com.kieronquinn.app.smartspacer.sdk.model.smartspace.Icon as SmartspacerIcon
import com.kieronquinn.app.smartspacer.sdk.model.smartspace.SmartspaceTarget
import com.kieronquinn.app.smartspacer.sdk.model.smartspace.TapAction
import com.kieronquinn.app.smartspacer.sdk.model.smartspace.TargetTemplate
import com.kieronquinn.app.smartspacer.sdk.model.smartspace.Text
import com.kieronquinn.app.smartspacer.sdk.provider.SmartspacerTargetProvider
import java.time.LocalDate

class GreetingTarget : SmartspacerTargetProvider() {
    override fun getSmartspaceTargets(smartspacerId: String): List<SmartspaceTarget> {
        val context = provideContext()
        val today = LocalDate.now()
        val (title, subtitle) = AppData.greeting(context, today)
        val result = mutableListOf<SmartspaceTarget>()

        result += TargetTemplate.Basic(
            id = "artem_greeting_$smartspacerId",
            componentName = ComponentName(context, GreetingTarget::class.java),
            title = Text(title),
            subtitle = Text(subtitle),
            icon = SmartspacerIcon(AndroidIcon.createWithResource(context, android.R.drawable.ic_menu_today)),
            onClick = TapAction(intent = Intent(context, SettingsActivity::class.java))
        ).create()

        // Исторический факт — самостоятельный Target, не часть утреннего приветствия.
        HistoryFacts.forDate(today)?.let { fact ->
            result += TargetTemplate.Basic(
                id = "artem_history_${today}_${smartspacerId}",
                componentName = ComponentName(context, GreetingTarget::class.java),
                title = Text("Интересный факт · ${fact.category}"),
                subtitle = Text("${fact.title}: ${fact.body}"),
                icon = SmartspacerIcon(AndroidIcon.createWithResource(context, android.R.drawable.ic_menu_info_details)),
                onClick = TapAction(intent = Intent(context, SettingsActivity::class.java))
            ).create()
        }
        return result
    }

    override fun getConfig(smartspacerId: String?): Config = Config(
        label = "Artem Greeting",
        description = "Приветствия, погода, праздники и исторические факты для Артёма",
        icon = AndroidIcon.createWithResource(provideContext(), android.R.drawable.ic_menu_my_calendar),
        configActivity = Intent(provideContext(), SettingsActivity::class.java),
        refreshPeriodMinutes = 60
    )

    override fun onDismiss(smartspacerId: String, targetId: String): Boolean = false
}
