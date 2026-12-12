package io.github.iseaprojects.rivo.player

import androidx.media3.common.Format
import androidx.media3.extractor.text.DefaultSubtitleParserFactory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The caption sidecars are only attached when [DefaultSubtitleParserFactory] can turn the
 * file into cues, so the parser set has to cover every MIME type [StreamPlanner] can emit.
 *
 * This is the part of the caption path that does not need a device: the formats below are the
 * only ones `StreamPlanner.mimeOf` produces (`vtt`, `srt`, `ttml`/`dfxp`), and a media3 update
 * that dropped one of their parsers would silently remove that caption track instead of
 * failing at render time.
 */
class SubtitleParserCoverageTest {

    private val parsers = DefaultSubtitleParserFactory()

    @Test
    fun `every subtitle format the planner emits has a parser`() {
        listOf(
            StreamPlanner.MIME_VTT,
            StreamPlanner.MIME_SRT,
            StreamPlanner.MIME_TTML,
        ).forEach { mime ->
            assertTrue("no parser for $mime", parsers.supportsFormat(format(mime)))
        }
    }

    @Test
    fun `an unknown container is rejected instead of rendered`() {
        assertFalse(parsers.supportsFormat(format("application/x-not-a-subtitle")))
    }

    private fun format(mime: String) = Format.Builder().setSampleMimeType(mime).build()
}
