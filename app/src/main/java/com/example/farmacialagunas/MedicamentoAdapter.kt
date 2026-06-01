package com.example.farmacialagunas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MedicamentoAdapter(private var listaMedicamentos: List<Medicamento>) :
    RecyclerView.Adapter<MedicamentoAdapter.MedicamentoViewHolder>() {

    class MedicamentoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tv_item_nombre)
        val tvPrincipio: TextView = view.findViewById(R.id.tv_item_principio)
        val tvStock: TextView = view.findViewById(R.id.tv_item_stock)
        val tvVencimiento: TextView = view.findViewById(R.id.tv_item_vencimiento)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicamentoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medicamento, parent, false)
        return MedicamentoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicamentoViewHolder, position: Int) {
        val medicamento = listaMedicamentos[position]
        holder.tvNombre.text = medicamento.nombre
        holder.tvPrincipio.text = medicamento.principioActivo
        holder.tvStock.text = medicamento.stock.toString()
        holder.tvVencimiento.text = "Vence: ${medicamento.fechaVencimiento}"
    }

    override fun getItemCount(): Int = listaMedicamentos.size

    fun actualizarLista(nuevaLista: List<Medicamento>) {
        this.listaMedicamentos = nuevaLista
        notifyDataSetChanged()
    }
}