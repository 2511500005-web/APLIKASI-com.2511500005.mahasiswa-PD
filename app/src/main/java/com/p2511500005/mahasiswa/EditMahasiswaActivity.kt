package com.p2511500005.mahasiswa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.p2511500005.mahasiswa.api.HasilApi
import com.p2511500005.mahasiswa.api.MahasiswaRepository
import com.p2511500005.mahasiswa.databinding.ActivityEditMahasiswaBinding
import com.p2511500005.mahasiswa.model.Mahasiswa
import com.p2511500005.mahasiswa.model.MahasiswaRequest
import kotlinx.coroutines.launch

class REditMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditMahasiswaBinding
    private var mahasiswaId: Int = -1

    companion object {
        private const val EXTRA_ID = "EXTRA_ID"
        private const val EXTRA_NAMA = "EXTRA_NAMA"
        private const val EXTRA_NIM = "EXTRA_NIM"
        private const val EXTRA_JURUSAN = "EXTRA_JURUSAN"

        // Dipanggil dari MainActivity dengan data mahasiswa yang dipilih
        fun newIntent(context: Context, m: Mahasiswa): Intent =
            Intent(context, EditMahasiswaActivity::class.java)
                .putExtra(EXTRA_ID, m.id)
                .putExtra(EXTRA_NAMA, m.nama)
                .putExtra(EXTRA_NIM, m.nim)
                .putExtra(EXTRA_JURUSAN, m.jurusan)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mahasiswaId = intent.getIntExtra(EXTRA_ID, -1)
        if (mahasiswaId <= 0) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Pre-fill form dari Intent
        binding.tvIdInfo.text = "ID: $mahasiswaId"
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA))
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM))
        binding.etJurusan.setText(intent.getStringExtra(EXTRA_JURUSAN))

        binding.btnSimpan.setOnClickListener { update() }
        binding.btnBatal.setOnClickListener { finish() }
    }

    private fun update() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusan = binding.etJurusan.text.toString().trim()

        // Validasi client-side
        binding.tilNama.error = null
        binding.tilNim.error = null
        binding.tilJurusan.error = null

        if (nama.isEmpty() || nim.isEmpty() || jurusan.isEmpty()) {
            Toast.makeText(this, "Lengkapi nama, NIM, dan jurusan", Toast.LENGTH_SHORT).show()
            return
        }
        if (nim.length < 8) {
            binding.tilNim.error = "NIM minimal 8 karakter"
            return
        }

        setLoading(true)

        // PUT ke server
        lifecycleScope.launch {
            val req = MahasiswaRequest(nim, nama, jurusan)
            when (val hasil = MahasiswaRepository.ubah(mahasiswaId, req)) {
                is HasilApi.Sukses -> {
                    Toast.makeText(this@EditMahasiswaActivity, "Diupdate", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK) // pemicu refresh di MainActivity
                    finish()
                }
                is HasilApi.Gagal -> {
                    setLoading(false)
                    Toast.makeText(this@EditMahasiswaActivity, hasil.pesan, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(aktif: Boolean) {
        binding.btnSimpan.isEnabled = !aktif
        binding.btnSimpan.text = if (aktif) "Mengupdate..." else "UPDATE"
        binding.progressBar.visibility = if (aktif) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}