package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.VectorCreatureArtRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `packed vector creature art loads all 649 entries and parses paths`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val all = VectorCreatureArtRegistry.ensureLoaded(context)
    assertEquals("Expected all 649 packed vector creatures", 649, all.size)

    val sampleIds = listOf("mm24-aarakocra-aeromancer", "wow-thrall", "au-abjurer-archmage")
    for (id in sampleIds) {
      val art = VectorCreatureArtRegistry.getVectorArt(context, id)
      assertNotNull("Expected packed vector art for $id", art)
      val paths = VectorCreatureArtRegistry.getOrParsePaths(art!!)
      assertTrue("Expected non-empty paths for $id", paths.isNotEmpty())
      assertEquals(art.paths.size, paths.size)
    }
  }
}
