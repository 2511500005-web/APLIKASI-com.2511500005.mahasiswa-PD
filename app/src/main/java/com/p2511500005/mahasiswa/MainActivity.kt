package com.p2511500005.mahasiswa

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.p2511500005.mahasiswa.api.HasilApi
import com.p2511500005.mahasiswa.api.MahasiswaRepository
import com.p2511500005.mahasiswa.databinding.ActivityMainBinding
import com.p2511500005.mahasiswa.model.Mahasiswa
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MahasiswaAdapter

    private var modeTroubleshoot = false
    private var statusWarna = Tema.HIJAU

    // Tambah (P11): jika RESULT_OK, data baru sudah tersimpan -> refresh list
    private val tambahLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) refreshList()
    }

    // Edit (P12): jika RESULT_OK, data sudah diubah -> refresh list
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) refreshList()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            onItemClick = { showDetail(it.id) }, // klik item -> GET by ID
            onEdit = { bukaEdit(it) },           // tombol Edit -> form edit
            onHapus = { konfirmasiHapus(it) }    // tombol Hapus -> konfirmasi
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    private fun setupActions() {
        binding.btnTambah.setOnClickListener {
            tambahLauncher.launch(Intent(this, TambahMahasiswaActivity::class.java))
        }
        binding.btnCari.setOnClickListener {
            loadData(binding.etSearch.text.toString().trim())
        }
        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }
        binding.btnTroubleshoot.setOnClickListener {
            modeTroubleshoot = !modeTroubleshoot
            terapkanTema()
        }
    }

    // Mode troubleshooting: latar kuning, teks merah. Data dan fungsi tetap sama.
    private fun terapkanTema() {
        val latar = if (modeTroubleshoot) Tema.KUNING else Tema.PUTIH
        val teks = if (modeTroubleshoot) Tema.MERAH else Tema.HITAM
        val tombol = if (modeTroubleshoot) Tema.KUNING_MUDA else Tema.UNGU_MUDA

        binding.root.setBackgroundColor(latar)

        listOf(binding.tvJudul, binding.tvEmpty, binding.etSearch).forEach {
            it.setTextColor(teks)
        }

        listOf(binding.btnTambah, binding.btnCari, binding.btnReset, binding.btnTroubleshoot).forEach {
            it.setTextColor(teks)
            it.backgroundTintList = ColorStateList.valueOf(tombol)
        }

        binding.btnTroubleshoot.text = if (modeTroubleshoot) "Mode Normal" else "Mode Troubleshooting"
        binding.tvConnectionStatus.setTextColor(if (modeTroubleshoot) Tema.MERAH else statusWarna)

        adapter.setTroubleshootMode(modeTroubleshoot)
    }

    private fun refreshList() {
        loadData(binding.etSearch.text.toString().trim())
    }

    // GET semua data, atau GET ?search= jika keyword diisi
    private fun loadData(keyword: String = "") {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.tvEmpty.visibility = View.GONE

            when (val hasil = MahasiswaRepository.ambilSemua(keyword)) {
                is HasilApi.Sukses -> {
                    adapter.updateData(hasil.data)
                    binding.tvJudul.text = "Data Mahasiswa (${hasil.data.size})"

                    if (hasil.data.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = if (keyword.isEmpty()) {
                            "Belum ada data mahasiswa"
                        } else {
                            "Tidak ditemukan untuk \"$keyword\""
                        }
                    }
                    setStatus("Status: Terhubung (${hasil.data.size} data)", Tema.HIJAU)
                }
                is HasilApi.Gagal -> {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Gagal memuat data"
                    setStatus("Status: ${hasil.pesan}", Tema.MERAH)
                }
            }

            binding.progressBar.visibility = View.GONE
        }
    }

    // GET by ID: dipanggil saat item diklik
    private fun showDetail(id: Int) {
        lifecycleScope.launch {
            when (val hasil = MahasiswaRepository.ambilDetail(id)) {
                is HasilApi.Sukses -> tampilkanDialogDetail(hasil.data)
                is HasilApi.Gagal -> {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Gagal memuat detail")
                        .setMessage(hasil.pesan)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }

    private fun tampilkanDialogDetail(m: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle(m.nama)
            .setMessage("ID: ${m.id}\nNIM: ${m.nim}\nJurusan: ${m.jurusan}")
            .setPositiveButton("Edit") { _, _ -> bukaEdit(m) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    // Edit (P12): pindah ke EditMahasiswaActivity dengan data awal lewat Intent
    private fun bukaEdit(m: Mahasiswa) {
        editLauncher.launch(EditMahasiswaActivity.newIntent(this, m))
    }

    // Hapus (P12): selalu konfirmasi dulu karena DELETE tidak bisa di-undo
    private fun konfirmasiHapus(m: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Yakin hapus ${m.nama} (${m.nim})? Tindakan tidak bisa dibatalkan.")
            .setPositiveButton("Hapus") { _, _ -> hapus(m) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapus(m: Mahasiswa) {
        lifecycleScope.launch {
            when (val hasil = MahasiswaRepository.hapus(m.id)) {
                is HasilApi.Sukses -> {
                    Toast.makeText(this@MainActivity, "Dihapus", Toast.LENGTH_SHORT).show()
                    refreshList()
                }
                is HasilApi.Gagal -> {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Gagal hapus")
                        .setMessage(hasil.pesan)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }

    private fun setStatus(teks: String, warna: Int) {
        binding.tvConnectionStatus.text = teks
        statusWarna = warna
        binding.tvConnectionStatus.setTextColor(if (modeTroubleshoot) Tema.MERAH else warna)
    }
}