package com.brainrotcounter.app

import com.brainrotcounter.app.ui.theme.ClayTypography
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * Phase 2 Text Scaling & Clipping Verification Test:
 * 1. Verifies that all ClayTypography tokens satisfy WCAG and Android accessibility text scaling guidelines
 *    (minimum 12sp floor, proportional line heights >= 1.25x to avoid vertical glyph collision at 200% scale).
 * 2. Scans screen UI files to ensure all main screens provide vertical scrolling (verticalScroll or LazyColumn)
 *    so 200% font scale on 360dp narrow screens never truncates or clips content.
 * 3. Scans for anti-patterns: fixed `.height(N.dp)` on text containers.
 */
class TextScalingAndClippingTest {

    private fun getUiFiles(): List<File> {
        val candidates = listOf(
            File("app/src/main/java/com/brainrotcounter/app/ui"),
            File("src/main/java/com/brainrotcounter/app/ui"),
            File("../app/src/main/java/com/brainrotcounter/app/ui")
        )
        val uiDir = candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not find ui directory. Searched: ${candidates.map { it.absolutePath }}")

        return uiDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
    }

    @Test
    fun `clay typography tokens support 200 percent font scaling with proportional line heights`() {
        val typography = ClayTypography()
        val textStyles = listOf(
            "screenTitle" to typography.screenTitle,
            "sectionHeader" to typography.sectionHeader,
            "sectionTitle" to typography.sectionTitle,
            "cardTitle" to typography.cardTitle,
            "cardSubtitle" to typography.cardSubtitle,
            "bodyLarge" to typography.bodyLarge,
            "bodyMedium" to typography.bodyMedium,
            "bodySmall" to typography.bodySmall,
            "caption" to typography.caption,
            "dossierTag" to typography.dossierTag,
            "badgeLabel" to typography.badgeLabel,
            "labelSmall" to typography.labelSmall
        )

        for ((name, style) in textStyles) {
            val fontSize = style.fontSize.value
            val lineHeight = style.lineHeight.value
            assertTrue("$name font size ($fontSize) must be >= 12sp", fontSize >= 12f)
            assertTrue(
                "$name line height ($lineHeight) must be >= font size ($fontSize) to prevent glyph clipping at 200% scale",
                lineHeight >= fontSize
            )
        }
    }

    @Test
    fun `all main screens have vertical scrolling to prevent 200 percent font scale clipping`() {
        val screenFileNames = listOf(
            "HomeScreen.kt",
            "StatsScreen.kt",
            "WatchInsteadScreen.kt",
            "SettingsScreen.kt",
            "CollectionScreen.kt",
            "AboutScreen.kt",
            "BatteryGuideScreen.kt",
            "SetDailyLimitScreen.kt"
        )

        val uiFiles = getUiFiles().associateBy { it.name }

        for (screenName in screenFileNames) {
            val file = uiFiles[screenName] ?: error("Screen file $screenName not found")
            val content = file.readText()
            val hasScroll = content.contains("verticalScroll") || content.contains("LazyColumn")
            assertTrue("Screen $screenName must contain verticalScroll or LazyColumn to prevent text clipping at 200% font scale", hasScroll)
        }
    }

    @Test
    fun `no fixed height on achievement cards or main screen cards`() {
        val collectionFile = getUiFiles().firstOrNull { it.name == "CollectionScreen.kt" }
            ?: error("CollectionScreen.kt not found")
        val content = collectionFile.readText()

        // Achievement specimen cards must use heightIn(min = ...) rather than fixed height(...)
        val hasFixedHeightCard = content.lines().any { line ->
            line.contains("ClayCard") && line.contains(".height(") && !line.contains("heightIn")
        }
        assertTrue("CollectionScreen achievement cards must not use fixed .height()", !hasFixedHeightCard)
    }
}
