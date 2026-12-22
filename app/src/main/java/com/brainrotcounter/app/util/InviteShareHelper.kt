package com.brainrotcounter.app.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.FileProvider
import com.brainrotcounter.app.R
import java.io.File
import java.io.FileOutputStream

/**
 * Offline-safe helper for sharing BrainRot Counter invites with a bundled banner image,
 * app description, and Google Play Store link.
 */
object InviteShareHelper {
    const val PACKAGE_NAME = "com.brainrotcounter.app"
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=$PACKAGE_NAME"

    const val APP_DESCRIPTION =
        "Watch your brain transform as you scroll short videos! " +
        "BrainRot Counter is a 100% offline, privacy-first mindful reel counter " +
        "with a living code-drawn companion brain and daily limits."

    fun buildInviteText(): String {
        return "🧠 Try BrainRot Counter!\n\n" +
            "$APP_DESCRIPTION\n\n" +
            "📲 Download on Google Play:\n$PLAY_STORE_URL"
    }

    fun shareAppInvite(context: Context) {
        val shareText = buildInviteText()
        val imageUri = prepareInviteBannerUri(context)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            if (imageUri != null) {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                clipData = ClipData.newRawUri("BrainRot Counter Invite", imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            putExtra(Intent.EXTRA_SUBJECT, "BrainRot Counter — Mindful Reel Counter")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooser = Intent.createChooser(shareIntent, "Invite Friends to BrainRot Counter").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun prepareInviteBannerUri(context: Context) = runCatching {
        val inviteDir = File(context.cacheDir, "invite").apply { mkdirs() }
        val outFile = File(inviteDir, "brainrot_invite.png")
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.invite_banner)
        if (bitmap != null) {
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
        } else {
            null
        }
    }.getOrNull()
}

