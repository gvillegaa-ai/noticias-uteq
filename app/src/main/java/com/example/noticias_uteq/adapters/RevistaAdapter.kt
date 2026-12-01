package com.example.noticias_uteq.adapters

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.noticias_uteq.R
import com.example.noticias_uteq.models.Revista
import com.example.noticias_uteq.utils.UrlUtils

class RevistaAdapter(
    private val context: Context,
    private val dataSource: List<Revista>,
) : BaseAdapter() {

    private val inflater: LayoutInflater =
        context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    override fun getCount(): Int = dataSource.size
    override fun getItem(position: Int): Any = dataSource[position]
    override fun getItemId(position: Int): Long = dataSource[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val rowView = convertView ?: inflater.inflate(R.layout.item_revista, parent, false)

        val imgPortada = rowView.findViewById<ImageView>(R.id.imgPortadaRevista)
        val txtTitulo = rowView.findViewById<TextView>(R.id.txtTituloRevista)
        val txtAnioMes = rowView.findViewById<TextView>(R.id.txtAnioMesRevista)
        val txtEnlace = rowView.findViewById<TextView>(R.id.txtEnlaceRevista)
        val btnEnlace = rowView.findViewById<View>(R.id.btnEnlaceRevista)

        val revista = getItem(position) as Revista

        txtTitulo.text = revista.titulo.orEmpty()
        val anioVal = revista.anio ?: 0
        val mesVal = revista.mesTexto
        txtAnioMes.text = context.getString(R.string.anio_mes_revista, anioVal, mesVal)

        val linkUrl = revista.enlaceUrl
        txtEnlace.text = linkUrl
        txtEnlace.paintFlags = txtEnlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        Glide.with(context)
            .load(revista.imagen.orEmpty())
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(imgPortada)

        val clickListener = View.OnClickListener {
            UrlUtils.abrirEnlace(context, revista.enlaceUrl)
        }

        rowView.setOnClickListener(clickListener)
        btnEnlace?.setOnClickListener(clickListener)
        txtEnlace.setOnClickListener(clickListener)
        imgPortada.setOnClickListener(clickListener)

        return rowView
    }
}
