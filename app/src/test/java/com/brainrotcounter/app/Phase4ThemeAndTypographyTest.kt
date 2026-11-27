package com.brainrotcounter.app

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * CI-style lint & grep verification for Phase 4:
 * 1. Fails if any UI file outside Color.kt contains a Color literal (Color(0x... or Color.rgb)
 * 2. Fails if any UI file contains emoji Unicode glyphs
 * 3. Fails if any UI file contains fontSize < 12.sp
 */
class Phase4ThemeAndTypographyTest {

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
    fun `no hardcoded Color literals in UI files outside Color kt`() {
        val uiFiles = getUiFiles().filter { !it.name.equals("Color.kt", ignoreCase = true) }
        val violations = mutableListOf<String>()

        val colorLiteralRegex = Regex("""Color\s*\(\s*0x[0-9a-fA-F]+|Color\.rgb\s*\(""")

        for (file in uiFiles) {
            file.readLines(Charsets.UTF_8).forEachIndexed { index, line ->
                // Skip comments if line starts with // or *
                val trimmed = line.trim()
                if (!trimmed.startsWith("//") && !trimmed.startsWith("*") && colorLiteralRegex.containsMatchIn(line)) {
                    violations.add("${file.name}:${index + 1}: $trimmed")
                }
            }
        }

        if (violations.isNotEmpty()) {
            fail("Found hardcoded Color literals in UI files (allowed only in Color.kt):\n" + violations.joinToString("\n"))
        }
    }

    @Test
    fun `no emoji glyphs in UI files`() {
        val uiFiles = getUiFiles()
        val violations = mutableListOf<String>()

        for (file in uiFiles) {
            file.readLines(Charsets.UTF_8).forEachIndexed { index, line ->
                val trimmed = line.trim()
                if (!trimmed.startsWith("//") && !trimmed.startsWith("*")) {
                    var i = 0
                    while (i < line.length) {
                        val cp = line.codePointAt(i)
                        // Detect emojis: Miscellaneous Symbols (2600-26FF), Dingbats (2700-27BF),
                        // Emoticons & Pictographs (1F300-1FAFF)
                        if ((cp in 0x1F300..0x1FAFF) || (cp in 0x2600..0x26FF) || (cp in 0x2700..0x27BF)) {
                            violations.add("${file.name}:${index + 1}: $trimmed (codepoint: $cp)")
                            break
                        }
                        i += Character.charCount(cp)
                    }
                }
            }
        }

        if (violations.isNotEmpty()) {
            fail("Found emoji glyphs in UI files (use InkIcons instead):\n" + violations.joinToString("\n"))
        }
    }

    @Test
    fun `typography floor - no fontSize below 12sp anywhere in UI files`() {
        val uiFiles = getUiFiles()
        val violations = mutableListOf<String>()

        // Match fontSize = 0-11.sp or copy(fontSize = 0-11.sp)
        val smallFontSizeRegex = Regex("""fontSize\s*=\s*([0-9]|1[0-1])(\.[0-9]+)?\.sp""")

        for (file in uiFiles) {
            file.readLines(Charsets.UTF_8).forEachIndexed { index, line ->
                val trimmed = line.trim()
                if (!trimmed.startsWith("//") && !trimmed.startsWith("*") && smallFontSizeRegex.containsMatchIn(line)) {
                    violations.add("${file.name}:${index + 1}: $trimmed")
                }
            }
        }

        if (violations.isNotEmpty()) {
            fail("Found typography below 12sp in UI files (floor is 12sp):\n" + violations.joinToString("\n"))
        }
    }

    @Test
    fun `ui directory is discovered and non-empty`() {
        val uiFiles = getUiFiles()
        assertTrue("UI files should be present and discovered", uiFiles.size >= 10)
    }
}
