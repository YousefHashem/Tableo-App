package com.yousefh.tableo.core.diagnostics

import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrashReporter @Inject constructor() {

    fun recordNonFatal(
        tag: String,
        throwable: Throwable,
        httpCode: Int? = null,
        errorCode: String? = null,
    ) {
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.setCustomKey("last_event_tag", tag)
        if (httpCode != null) crashlytics.setCustomKey("last_http_code", httpCode)
        if (errorCode != null) crashlytics.setCustomKey("last_error_code", errorCode)
        crashlytics.recordException(throwable)
    }
}