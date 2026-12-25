package com.example

import com.example.data.SupabaseClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun printSupabaseProductImageUrls() {
    println("AI_STUDIO_TEST: Running test...")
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

  @Test
  fun testColumnErrorExtraction() {
    val err1 = """{"code":"PGRST204","details":null,"hint":null,"message":"Could not find the 'appVersionName' column of 'users' in the schema cache"}"""
    assertTrue(SupabaseClient.isColumnError(err1))
    assertEquals("appVersionName", SupabaseClient.extractMissingColumn(err1))

    val err2 = """{"code":"42703","message":"column \"latestVersionCode\" of relation \"app_content\" does not exist"}"""
    assertTrue(SupabaseClient.isColumnError(err2))
    assertEquals("latestVersionCode", SupabaseClient.extractMissingColumn(err2))
  }
}

