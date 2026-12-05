package com.example.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Safely checks whether Firebase has been initialized via google-services.json.
 * Returns null/false while Firebase is detached so unconfigured builds never
 * throw Default FirebaseApp is not initialized errors at runtime.
 */
object FirebaseBackendConfig {

    fun isConfigured(context: Context): Boolean {
        return runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        }.getOrDefault(false)
    }

    fun authOrNull(context: Context): FirebaseAuth? {
        if (!isConfigured(context)) return null
        return runCatching { Firebase.auth }.getOrNull()
    }

    fun firestoreOrNull(context: Context): FirebaseFirestore? {
        if (!isConfigured(context)) return null
        val appContext = context.applicationContext
        val dbIdRes = appContext.resources.getIdentifier(
            "firestore_database_id",
            "string",
            appContext.packageName,
        )
        return runCatching {
            if (dbIdRes != 0) {
                val databaseId = appContext.getString(dbIdRes).trim()
                if (databaseId.isNotEmpty()) {
                    FirebaseFirestore.getInstance(databaseId)
                } else {
                    FirebaseFirestore.getInstance()
                }
            } else {
                FirebaseFirestore.getInstance()
            }
        }.getOrNull()
    }

    fun defaultWebClientIdOrNull(context: Context): String? {
        val appContext = context.applicationContext
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (resId == 0) return null
        return runCatching { appContext.getString(resId).trim().takeIf { it.isNotEmpty() } }
            .getOrNull()
    }
}
