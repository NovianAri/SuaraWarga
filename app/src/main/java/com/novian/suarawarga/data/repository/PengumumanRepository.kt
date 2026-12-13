package com.novian.suarawarga.data.repository

import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.data.model.PengumumanInput
import com.novian.suarawarga.data.remote.Supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class PengumumanRepository {

    private fun tabel() = Supabase.client.from("pengumuman")

    // Ambil semua kolom + nama pembuat dari tabel profil (join lewat pengguna_id)
    private val kolom = Columns.raw("*, profil(nama_lengkap)")

    fun idPenggunaSaatIni(): String? = Supabase.client.auth.currentUserOrNull()?.id

    // R: daftar pengumuman, bisa difilter per kategori (null = semua)
    // R: daftar pengumuman, bisa difilter per kategori (null = semua)
    // dan dicari berdasarkan kata kunci di judul ATAU isi (tidak peka huruf besar/kecil)
    suspend fun ambilSemua(kategori: String? = null, kataKunci: String = ""): List<Pengumuman> {
        // Buang karakter yang punya arti khusus di filter PostgREST
        val kata = kataKunci.trim().replace(Regex("""[,()%*\\]"""), "")
        return tabel().select(kolom) {
            filter {
                if (kategori != null) eq("kategori", kategori)
                if (kata.isNotEmpty()) or {
                    ilike("judul", "%$kata%")
                    ilike("isi", "%$kata%")
                }
            }
            order("dibuat_pada", Order.DESCENDING)
        }.decodeList()
    }

    // R: hanya pengumuman buatan pengguna yang sedang login
    suspend fun ambilMilikSaya(): List<Pengumuman> {
        val idSaya = idPenggunaSaatIni() ?: return emptyList()
        return tabel().select(kolom) {
            filter { eq("pengguna_id", idSaya) }
            order("dibuat_pada", Order.DESCENDING)
        }.decodeList()
    }

    // R: satu pengumuman berdasarkan id (untuk DetailPengumumanScreen)
    suspend fun ambilById(id: Long): Pengumuman =
        tabel().select(kolom) {
            filter { eq("id", id) }
        }.decodeSingle()

    // C
    suspend fun tambah(input: PengumumanInput) {
        tabel().insert(input)
    }

    // U
    suspend fun ubah(id: Long, input: PengumumanInput) {
        tabel().update(input) {
            filter { eq("id", id) }
        }
    }

    // D
    suspend fun hapus(id: Long) {
        tabel().delete {
            filter { eq("id", id) }
        }
    }
}