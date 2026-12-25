package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SupabaseClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    assertEquals("Mercury Shop", appName)
  }

  @Test
  fun printSupabaseProductImageUrls() {
    println("AI_STUDIO_TEST: Running Robolectric test...")
    val url = SupabaseClient.supabaseUrl
    val key = SupabaseClient.supabaseAnonKey
    println("AI_STUDIO_TEST: Supabase URL = $url")
    println("AI_STUDIO_TEST: Supabase Key Length = ${key.length}")
    if (url.isNotEmpty() && url != "YOUR_SUPABASE_URL") {
      runBlocking {
        try {
          val response = SupabaseClient.api.getProducts()
          if (response.isSuccessful) {
            val products = response.body() ?: emptyList()
            println("AI_STUDIO_TEST: Found ${products.size} products:")
            products.forEach { p ->
              println("AI_STUDIO_TEST: - Name: ${p.name}, Image1: ${p.imageUrl}, Image2: ${p.imageUrl2}, Image3: ${p.imageUrl3}")
            }
          } else {
            println("AI_STUDIO_TEST: Response not successful. Code: ${response.code()}, Error: ${response.errorBody()?.string()}")
          }
        } catch (e: Exception) {
          println("AI_STUDIO_TEST: Error occurred during request: ${e.message}")
          e.printStackTrace()
        }
      }
    } else {
      println("AI_STUDIO_TEST: Supabase is not configured.")
    }
  }
}

