package com.halhaplus.radar.di

import android.content.Context
import com.halhaplus.radar.data.local.RadarDatabase
import com.halhaplus.radar.data.preferences.RadarPreferences
import com.halhaplus.radar.data.repository.RadarRepository
import com.halhaplus.radar.engine.ActiveNotificationStore
import com.halhaplus.radar.engine.AutoReplyManager
import com.halhaplus.radar.engine.DeduplicationCache
import com.halhaplus.radar.engine.HuntActionExecutor
import com.halhaplus.radar.engine.HuntAlertDispatcher
import com.halhaplus.radar.engine.HuntOverlayManager
import com.halhaplus.radar.engine.MessageFilterEngine
import com.halhaplus.radar.engine.RadarNotificationHelper

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: RadarDatabase by lazy {
        RadarDatabase.create(appContext)
    }

    val preferences: RadarPreferences by lazy {
        RadarPreferences(appContext)
    }

    val repository: RadarRepository by lazy {
        RadarRepository(
            ruleDao = database.ruleDao(),
            huntLogDao = database.huntLogDao(),
            preferences = preferences
        )
    }

    val deduplicationCache: DeduplicationCache by lazy {
        DeduplicationCache(windowMillis = 10_000L)
    }

    val filterEngine: MessageFilterEngine by lazy {
        MessageFilterEngine()
    }

    val notificationHelper: RadarNotificationHelper by lazy {
        RadarNotificationHelper(appContext)
    }

    val activeNotificationStore: ActiveNotificationStore by lazy {
        ActiveNotificationStore(maxEntries = 50)
    }

    val actionExecutor: HuntActionExecutor by lazy {
        HuntActionExecutor(
            context = appContext,
            notificationStore = activeNotificationStore
        )
    }

    val overlayManager: HuntOverlayManager by lazy {
        HuntOverlayManager(
            context = appContext,
            actionExecutor = actionExecutor,
            repository = repository
        )
    }

    val alertDispatcher: HuntAlertDispatcher by lazy {
        HuntAlertDispatcher(
            notificationHelper = notificationHelper,
            overlayManager = overlayManager
        )
    }

    val autoReplyManager: AutoReplyManager by lazy {
        AutoReplyManager(
            repository = repository,
            notificationStore = activeNotificationStore,
            actionExecutor = actionExecutor,
            alertDispatcher = alertDispatcher
        )
    }
}
