package com.example.hardware

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.ModelCapability
import com.example.core.model.UniversalModelRegistry
import com.example.data.AppDatabase
import com.example.data.ImportedModelEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class XiaomiBenchmarkAndPersistenceTest {

  @Test
  fun `imported models persist in Room and restore across registry instances`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val dao = db.importedModelDao()
      val uri = "content://com.android.externalstorage.documents/document/qwen2.5-3b-q4_k_m.gguf"
      dao.upsertImportedModel(
        ImportedModelEntity(
          uriString = uri,
          id = "user_model_1001",
          fileName = "qwen2.5-3b-q4_k_m.gguf",
          format = "GGUF",
          architecture = "qwen2",
          parameterCount = "3B",
          quantization = "Q4_K_M",
          contextLength = 4096,
          fileSizeFormatted = "1.92 GB",
          fileSizeBytes = 2060000000L,
          estimatedMemoryMb = 2200,
          capabilitiesCsv = "${ModelCapability.TEXT.name},${ModelCapability.CODE.name}",
          benchmarkTokPerSec = null
        )
      )

      val registry = UniversalModelRegistry(context, dao)
      registry.restorePersistedModels()

      val restored = registry.storedModels.value.find { it.filePath == uri }
      assertNotNull(restored)
      assertEquals("qwen2.5-3b-q4_k_m.gguf", restored!!.fileName)

      registry.updateBenchmarkSpeed(uri, 14.8f)
      val updated = registry.storedModels.value.find { it.filePath == uri }
      assertEquals(14.8f, updated?.benchmarkTokPerSec ?: 0f, 1e-4f)

      val removedPreset = registry.removeImportedModel("preset_qwen_3b")
      assertFalse(removedPreset)

      val removedImported = registry.removeImportedModel("user_model_1001")
      assertTrue(removedImported)
      assertTrue(dao.getAllImportedModelsOnce().isEmpty())
    } finally {
      db.close()
    }
  }
}
