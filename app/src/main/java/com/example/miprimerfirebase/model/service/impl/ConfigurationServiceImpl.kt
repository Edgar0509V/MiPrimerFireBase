package com.example.miprimerfirebase.model.service.impl

import com.example.miprimerfirebase.model.service.ConfigurationService
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.tasks.await

class ConfigurationServiceImpl : ConfigurationService {
    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    override suspend fun fetchConfiguration(): Boolean {
        return remoteConfig.fetchAndActivate().await()
    }

    override val isShowTaskEditButtonConfig: Boolean
        get() = remoteConfig.getBoolean(SHOW_TASK_EDIT_BUTTON_KEY)

    companion object {
        private const val SHOW_TASK_EDIT_BUTTON_KEY = "show_task_edit_button"
    }
}
