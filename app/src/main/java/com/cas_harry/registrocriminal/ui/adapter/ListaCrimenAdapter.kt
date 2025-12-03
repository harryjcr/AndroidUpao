package com.cas_harry.registrocriminal.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cas_harry.registrocriminal.data.modelo.Crimen
import com.cas_harry.registrocriminal.databinding.ItemListaCrimenBinding
import java.text.DateFormat
import java.util.UUID

class CrimenHolder(
    val binding: ItemListaCrimenBinding
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(crimen: Crimen, onCrimenPulsado: (crimenId: UUID) -> Unit) {
        binding.tituloCrimen.text = crimen.titulo
        binding.fechaCrimen.text = DateFormat.getDateInstance(DateFormat.FULL).format(crimen.fecha)
        binding.imagenResuelto.visibility = if (crimen.resuelto) View.VISIBLE else View.GONE

        binding.root.setOnClickListener {
            onCrimenPulsado(crimen.id)
        }
    }
}

class ListaCrimenAdapter(
    private var crimenes: List<Crimen>,
    private val onCrimenPulsado: (crimenId: UUID) -> Unit
) : RecyclerView.Adapter<CrimenHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CrimenHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemListaCrimenBinding.inflate(inflater, parent, false)
        return CrimenHolder(binding)
    }

    override fun onBindViewHolder(holder: CrimenHolder, position: Int) {
        val crimen = crimenes[position]
        holder.bind(crimen, onCrimenPulsado)
    }

    override fun getItemCount(): Int = crimenes.size

    fun updateCrimenes(newCrimenes: List<Crimen>) {
        crimenes = newCrimenes
        notifyDataSetChanged()
    }
}

