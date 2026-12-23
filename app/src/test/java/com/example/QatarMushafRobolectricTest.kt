package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.model.AppSettings
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.qatar.QatarMushafIndexData
import com.example.mushafs.qatar.QatarMushafMetadata
import com.example.mushafs.qatar.QatarMushafProfile
import com.example.mushafs.qatar.QatarMushafViewerScreen
import com.example.mushafs.qatar.QatarPageRecord
import com.example.mushafs.qatar.QatarPageReviewStatus
import com.example.mushafs.qatar.QatarPageValidationAndSorter
import com.example.mushafs.qatar.QatarPublishState
import com.example.ui.theme.QuranCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class QatarMushafRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun qatarPluginRegisteredIndependentlyWithoutRemovingOthers() {
        val ids = MushafsRegistry.allDefinitions.map { it.id }
        assertTrue(ids.contains(MushafsRegistry.BUILTIN_MADINAH_ID))
        assertTrue(ids.contains(QatarMushafProfile.MUSHAF_ID))
        assertTrue(ids.size >= 4)
    }

    @Test
    fun defaultMetadataIsUnpublishedAndDoesNotAssume604Pages() {
        val meta = QatarMushafMetadata()
        assertEquals(0, meta.expectedPageCount)
        assertEquals(QatarPublishState.UNPUBLISHED, meta.publishState)
        assertFalse(QatarPageValidationAndSorter.validateForPublish(meta).canPublish)
    }

    @Test
    fun filenameExtractionAndUnifiedNamingAndZipSafetyWork() {
        assertEquals(1, QatarPageValidationAndSorter.extractPageNumber("page_001.jpg"))
        assertEquals(42, QatarPageValidationAndSorter.extractPageNumber("qatar-v2-042.webp"))
        assertEquals(5, QatarPageValidationAndSorter.extractPageNumber("IMG_5.jpeg"))
        assertNull(QatarPageValidationAndSorter.extractPageNumber("cover.png"))

        assertEquals("page_001.jpg", QatarMushafProfile.formatUnifiedFileName(1, "jpeg"))
        assertEquals("page_012.png", QatarMushafProfile.formatUnifiedFileName(12, "PNG"))

        assertTrue(QatarPageValidationAndSorter.isSafeZipEntryName("pages/page_001.jpg"))
        assertFalse(QatarPageValidationAndSorter.isSafeZipEntryName("../evil.jpg"))
        assertFalse(QatarPageValidationAndSorter.isSafeZipEntryName("/etc/passwd.png"))
        assertFalse(QatarPageValidationAndSorter.isSafeZipEntryName("__MACOSX/._page_001.jpg"))
    }

    @Test
    fun magicBytesValidatorAcceptsImagesAndRejectsFakeFiles() {
        val fakeExe = "MZ\u0090\u0000notanimage12345".toByteArray()
        assertFalse(QatarPageValidationAndSorter.hasValidImageMagicBytes(fakeExe))

        val pngHeader = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0
        )
        assertTrue(QatarPageValidationAndSorter.hasValidImageMagicBytes(pngHeader))

        val jpgHeader = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0, 0, 0, 0, 0, 0, 0, 0
        )
        assertTrue(QatarPageValidationAndSorter.hasValidImageMagicBytes(jpgHeader))

        val webpHeader = "RIFF\u0000\u0000\u0000\u0000WEBP".toByteArray()
        assertTrue(QatarPageValidationAndSorter.hasValidImageMagicBytes(webpHeader))
    }

    @Test
    fun publishGateBlocksIncompleteOrUnverifiedEditionAndAllowsCompleteOne() {
        val pages = (1..3).map { p ->
            QatarPageRecord(
                pageNumber = p,
                fileName = QatarMushafProfile.formatUnifiedFileName(p, "jpg"),
                originalFileName = "p$p.jpg",
                extension = "jpg",
                fileSizeBytes = 100_000,
                widthPx = 1200,
                heightPx = 1700,
                sha256 = "hash_$p",
                reviewStatus = QatarPageReviewStatus.APPROVED
            )
        }
        val completeIndex = QatarMushafIndexData(
            isVerified = true,
            surahs = QatarMushafIndexData.defaultEmptySurahEntries().map { it.copy(startPage = 1) },
            ajza = QatarMushafIndexData.defaultEmptyJuzEntries().map { it.copy(startPage = 1) }
        )

        // Missing page 4 -> blocked
        val missingReport = QatarPageValidationAndSorter.validateForPublish(
            QatarMushafMetadata(
                expectedPageCount = 4,
                pages = pages,
                indexData = completeIndex,
                rightsConfirmed = true,
                aiFreeConfirmed = true
            )
        )
        assertFalse(missingReport.canPublish)
        assertEquals(listOf(4), missingReport.missingPages)

        // Duplicate page -> blocked
        val dupReport = QatarPageValidationAndSorter.validateForPublish(
            QatarMushafMetadata(
                expectedPageCount = 3,
                pages = pages + pages.first().copy(sha256 = "hash_dup"),
                indexData = completeIndex,
                rightsConfirmed = true,
                aiFreeConfirmed = true
            )
        )
        assertFalse(dupReport.canPublish)
        assertEquals(listOf(1), dupReport.duplicatePageNumbers)

        // Missing confirmations -> blocked
        val unconfirmed = QatarPageValidationAndSorter.validateForPublish(
            QatarMushafMetadata(
                expectedPageCount = 3,
                pages = pages,
                indexData = completeIndex,
                rightsConfirmed = false,
                aiFreeConfirmed = true
            )
        )
        assertFalse(unconfirmed.canPublish)

        // All checks pass (even with custom page count != 604!)
        val readyReport = QatarPageValidationAndSorter.validateForPublish(
            QatarMushafMetadata(
                expectedPageCount = 3,
                pages = pages,
                indexData = completeIndex,
                rightsConfirmed = true,
                aiFreeConfirmed = true
            )
        )
        assertTrue(readyReport.canPublish)
    }

    @Test
    fun viewerShowsHonestUnpublishedStateAndOpensAdminPasscodeGate() {
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                QatarMushafViewerScreen(
                    onBackToMushafs = {}
                )
            }
        }
        composeRule.onNodeWithTag("qatar_mushaf_viewer_root").assertIsDisplayed()
        composeRule.onNodeWithTag("qatar_empty_open_admin_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("qatar_admin_pin_input").assertIsDisplayed()
    }
}
