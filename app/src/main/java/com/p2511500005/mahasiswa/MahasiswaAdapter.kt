package com.p2511500005.mahasiswa

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.p2511500005.mahasiswa.databinding.ItemMahasiswaBinding
import com.p2511500005.mahasiswa.model.Mahasiswa

class MahasiswaAdapter(
    private val onItemClick: (Mahasiswa) -> Unit = {},
    private val onEdit: (Mahasiswa) -> Unit = {},
    private val onHapus: (Mahasiswa) -> Unit = {}
) : RecyclerView.Adapter<MahasiswaAdapter.ViewHolder>() {

    private var items: List<Mahasiswa> = emptyList()
    private var troubleshoot = false

    fun updateData(newData: List<Mahasiswa>) {
        items = newData
        notifyDataSetChanged()
    }

    fun setTroubleshootMode(aktif: Boolean) {
        troubleshoot = aktif
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemMahasiswaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(m: Mahasiswa) {
            val latar = if (troubleshoot) Tema.KUNING else Tema.PUTIH
            val teks = if (troubleshoot) Tema.MERAH else Tema.HITAM
            val tombol = if (troubleshoot) Tema.KUNING_MUDA else Tema.UNGU_MUDA

            binding.root.setBackgroundColor(latar)

            binding.tvNama.text = m.nama
            binding.tvNama.setTextColor(teks)

            binding.tvNim.text = "NIM: ${m.nim}"
            binding.tvNim.setTextColor(teks)

            binding.tvJurusan.text = m.jurusan
            binding.tvJurusan.setTextColor(if (troubleshoot) Tema.MERAH else Tema.ABU)

            binding.btnEdit.setTextColor(teks)
            binding.btnEdit.backgroundTintList = ColorStateList.valueOf(tombol)
            binding.btnHapus.setTextColor(teks)
            binding.btnHapus.backgroundTintList = ColorStateList.valueOf(tombol)

            binding.root.setOnClickListener { onItemClick(m) }
            binding.btnEdit.setOnClickListener { onEdit(m) }
            binding.btnHapus.setOnClickListener { onHapus(m) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemMahasiswaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}