// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.assist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.speech.RecognitionService
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import llc.singularitydefense.heimdall.companion.CompanionActivity

/**
 * Phase 1 assistant stub (§4.9 / docs/ASSISTANT-ROLE.md).
 *
 * The Operator assigns the GrapheneOS Digital assistant role to this app.
 * We never grab the role silently. The session opens the local companion
 * pane and does not ship screen, clipboard, or notification text off-device.
 */
class HeimdallVoiceInteractionService : VoiceInteractionService() {
    override fun onReady() {
        super.onReady()
        // Local only. No network is opened from this callback.
    }
}

class HeimdallAssistSessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        return HeimdallAssistSession(this)
    }
}

class HeimdallAssistSession(context: Context) : VoiceInteractionSession(context) {
    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        openCompanion()
        hide()
    }

    override fun onHandleAssist(state: AssistState) {
        // Discard AssistStructure. It is never uploaded. Phase 1 does not
        // parse it even on-device; the Operator sees the companion dashboard.
        openCompanion()
        hide()
    }

    private fun openCompanion() {
        val intent = Intent(context, CompanionActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(CompanionActivity.EXTRA_FROM_ASSIST, true)
        try {
            startAssistantActivity(intent)
        } catch (_: Throwable) {
            try {
                context.startActivity(intent)
            } catch (_: Throwable) {
            }
        }
    }
}

/**
 * Required by VoiceInteractionService metadata. We do not send audio
 * off-device; listening is refused locally.
 */
class HeimdallRecognitionService : RecognitionService() {
    override fun onStartListening(recognizerIntent: Intent, listener: Callback) {
        try {
            listener.error(SpeechRecognizer.ERROR_CLIENT)
        } catch (_: Throwable) {
        }
    }

    override fun onCancel(listener: Callback) = Unit

    override fun onStopListening(listener: Callback) = Unit
}

/** ACTION_ASSIST fallback when the role is assigned as an assist activity. */
class HeimdallAssistActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(
            Intent(this, CompanionActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(CompanionActivity.EXTRA_FROM_ASSIST, true),
        )
        finish()
    }
}
