package com.example.core.localization

import com.example.core.model.CompatibilityLevel
import com.example.core.model.ModelCapability
import com.example.files.FileCategory
import com.example.hardware.PerformanceMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {

  @Test
  fun `all hub tabs and titles are non-blank in both FA and EN`() {
    val screens = listOf("CHAT", "MODELS", "FILES", "IMAGE", "VOICE", "PERFORMANCE", "SETTINGS")
    for (screen in screens) {
      val fa = AppStrings.screenTitle(AppLanguage.FA, screen)
      val en = AppStrings.screenTitle(AppLanguage.EN, screen)
      assertTrue("Empty FA title for $screen", fa.isNotBlank())
      assertTrue("Empty EN title for $screen", en.isNotBlank())
      assertNotEquals("Expected localized difference for $screen", fa, en)
    }
  }

  @Test
  fun `all enum localization helpers return distinct non-blank FA and EN strings`() {
    PerformanceMode.entries.forEach { mode ->
      val faTitle = AppStrings.performanceModeTitle(mode, AppLanguage.FA)
      val enTitle = AppStrings.performanceModeTitle(mode, AppLanguage.EN)
      val faDesc = AppStrings.performanceModeDesc(mode, AppLanguage.FA)
      val enDesc = AppStrings.performanceModeDesc(mode, AppLanguage.EN)
      assertTrue(faTitle.isNotBlank() && enTitle.isNotBlank())
      assertTrue(faDesc.isNotBlank() && enDesc.isNotBlank())
      assertNotEquals(faTitle, enTitle)
    }

    FileCategory.entries.forEach { category ->
      val fa = AppStrings.fileCategoryLabel(category, AppLanguage.FA)
      val en = AppStrings.fileCategoryLabel(category, AppLanguage.EN)
      assertTrue(fa.isNotBlank() && en.isNotBlank())
      assertNotEquals(fa, en)
    }

    ModelCapability.entries.forEach { cap ->
      val fa = AppStrings.modelCapabilityLabel(cap, AppLanguage.FA)
      val en = AppStrings.modelCapabilityLabel(cap, AppLanguage.EN)
      assertTrue(fa.isNotBlank() && en.isNotBlank())
      assertNotEquals(fa, en)
    }

    CompatibilityLevel.entries.forEach { level ->
      val fa = AppStrings.compatibilityTitle(level, AppLanguage.FA)
      val en = AppStrings.compatibilityTitle(level, AppLanguage.EN)
      assertTrue(fa.isNotBlank() && en.isNotBlank())
      assertNotEquals(fa, en)
    }
  }

  @Test
  fun `hub headers and labels are non-blank and free of placeholder text`() {
    for (lang in AppLanguage.entries) {
      val strings = listOf(
        AppStrings.modelsTitle(lang),
        AppStrings.modelsSubtitle(lang),
        AppStrings.filesTitle(lang),
        AppStrings.filesSubtitle(lang),
        AppStrings.imageTitle(lang),
        AppStrings.imageNoticeBanner(lang),
        AppStrings.voiceTitle(lang),
        AppStrings.voiceSubtitle(lang),
        AppStrings.hardwareTitle(lang),
        AppStrings.hardwareSubtitle(lang),
        AppStrings.settingsTitle(lang),
        AppStrings.settingsSubtitle(lang),
        AppStrings.genReset(lang),
        AppStrings.securityGuaranteesTitle(lang)
      )
      strings.forEach { value ->
        assertTrue(value.isNotBlank())
        assertFalse(value.contains("TODO", ignoreCase = true))
      }
    }
  }
}
