package com.example.hardware

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class XiaomiOptimizerTest {

  @Test
  fun `benchmark auto-tuner prefers cooler thread count within 5 percent of peak`() {
    val samples = listOf(
      ThreadBenchmarkSample(
        threads = 2,
        promptMs = 950L,
        genMs = 2100L,
        promptTokensPerSec = 25.0f,
        genTokensPerSec = 15.3f,
        kvQ8Active = true,
        batteryTempCelsius = 34.0f
      ),
      ThreadBenchmarkSample(
        threads = 4,
        promptMs = 520L,
        genMs = 2010L,
        promptTokensPerSec = 48.0f,
        genTokensPerSec = 15.9f,
        kvQ8Active = true,
        batteryTempCelsius = 35.1f
      ),
      ThreadBenchmarkSample(
        threads = 6,
        promptMs = 460L,
        genMs = 2400L,
        promptTokensPerSec = 54.0f,
        genTokensPerSec = 13.3f,
        kvQ8Active = true,
        batteryTempCelsius = 36.4f
      )
    )

    val selection = XiaomiOptimizer.selectOptimalBenchmarkConfig(samples)
    assertNotNull(selection)
    selection!!
    // 15.3 / 15.9 = 96.2% >= 95%, so 2 big-core threads win for lower heat
    assertEquals(2, selection.optimalGenThreads)
    // Prompt prefill peaked at 6 threads
    assertEquals(6, selection.optimalPromptThreads)
    assertEquals(PerformanceMode.ECO_BATTERY, selection.recommendedMode)
  }

  @Test
  fun `benchmark auto-tuner selects higher thread count when gain exceeds 5 percent`() {
    val samples = listOf(
      ThreadBenchmarkSample(2, 900L, 3000L, 20f, 10.0f, true, 33f),
      ThreadBenchmarkSample(4, 500L, 2000L, 42f, 14.5f, true, 34f),
      ThreadBenchmarkSample(6, 480L, 2200L, 44f, 13.0f, true, 35f)
    )

    val selection = XiaomiOptimizer.selectOptimalBenchmarkConfig(samples)
    assertNotNull(selection)
    selection!!
    assertEquals(4, selection.optimalGenThreads)
    assertEquals(6, selection.optimalPromptThreads)
    assertEquals(PerformanceMode.HYPER_TURBO, selection.recommendedMode)
  }
}
