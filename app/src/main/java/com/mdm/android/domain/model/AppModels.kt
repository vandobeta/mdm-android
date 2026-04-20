package com.mdm.android.domain.model

data class ManagedApp(
    val packageName: String = "",
    val appName: String = "",
    val versionName: String = "",
    val versionCode: Int = 0,
    val isSystemApp: Boolean = false,
    val isBlocked: Boolean = false,
    val installTime: Long = 0L,
    val appSize: Long = 0L
)