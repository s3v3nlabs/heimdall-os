// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion

import android.app.Application
import llc.singularitydefense.heimdall.companion.cerberus.CerberusService

class CompanionApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            CerberusService.start(this)
        } catch (_: Throwable) {
            // Foreground-service start can fail before the user grants
            // notifications on API 33+; the Activity will retry.
        }
    }
}
