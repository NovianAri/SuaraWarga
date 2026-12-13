package com.novian.suarawarga

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.novian.suarawarga.data.remote.Supabase
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var hasil by remember { mutableStateOf("Menghubungkan ke Supabase...") }

            LaunchedEffect(Unit) {
                hasil = try {
                    val data = Supabase.client.from("pengumuman")
                        .select()
                        .decodeList<JsonObject>()
                    "✅ Terhubung! Jumlah pengumuman: ${data.size}"
                } catch (e: Exception) {
                    Log.e("TES_SUPABASE", "Gagal", e)
                    "❌ Gagal: ${e.message}"
                }
            }

            Text(hasil)
        }
    }
}