package com.example.noticias_uteq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.noticias_uteq.adapters.NoticiaAdapter
import com.example.noticias_uteq.adapters.RevistaAdapter
import com.example.noticias_uteq.adapters.VideoAdapter
import com.example.noticias_uteq.data.SupabaseManager
import com.example.noticias_uteq.models.Noticia
import com.example.noticias_uteq.models.Revista
import com.example.noticias_uteq.models.VideoYoutube
import com.example.noticias_uteq.utils.UrlUtils
import com.google.android.material.bottomnavigation.BottomNavigationView
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var headerSingleLayout: View
    private lateinit var headerDualLayout: View

    private lateinit var layoutNoticias: View
    private lateinit var layoutVideos: View
    private lateinit var layoutRevistas: View

    private lateinit var lvNoticias: ListView
    private lateinit var lvVideos: ListView
    private lateinit var lvRevistas: ListView

    private lateinit var pbNoticias: ProgressBar
    private lateinit var pbVideos: ProgressBar
    private lateinit var pbRevistas: ProgressBar

    private lateinit var txtErrorNoticias: TextView
    private lateinit var txtErrorVideos: TextView
    private lateinit var txtErrorRevistas: TextView

    private lateinit var bottomNavigation: BottomNavigationView

    private var noticiasLoaded = false
    private var videosLoaded = false
    private var revistasLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupBottomNavigation()

        cargarNoticias()
    }

    private fun initViews() {
        headerSingleLayout = findViewById(R.id.headerSingleLayout)
        headerDualLayout = findViewById(R.id.headerDualLayout)

        layoutNoticias = findViewById(R.id.layoutNoticias)
        layoutVideos = findViewById(R.id.layoutVideos)
        layoutRevistas = findViewById(R.id.layoutRevistas)

        lvNoticias = findViewById(R.id.lvNoticias)
        lvVideos = findViewById(R.id.lvVideos)
        lvRevistas = findViewById(R.id.lvRevistas)

        pbNoticias = findViewById(R.id.pbNoticias)
        pbVideos = findViewById(R.id.pbVideos)
        pbRevistas = findViewById(R.id.pbRevistas)

        txtErrorNoticias = findViewById(R.id.txtErrorNoticias)
        txtErrorVideos = findViewById(R.id.txtErrorVideos)
        txtErrorRevistas = findViewById(R.id.txtErrorRevistas)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        val footerNoticias = LayoutInflater.from(this).inflate(R.layout.footer_uteq, lvNoticias, false)
        lvNoticias.addFooterView(footerNoticias, null, false)

        val footerVideos = LayoutInflater.from(this).inflate(R.layout.footer_uteq, lvVideos, false)
        lvVideos.addFooterView(footerVideos, null, false)

        val footerRevistas = LayoutInflater.from(this).inflate(R.layout.footer_uteq, lvRevistas, false)
        lvRevistas.addFooterView(footerRevistas, null, false)

        txtErrorNoticias.setOnClickListener { cargarNoticias() }
        txtErrorVideos.setOnClickListener { cargarVideos() }
        txtErrorRevistas.setOnClickListener { cargarRevistas() }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_noticias -> {
                    mostrarHeaderNoticias()
                    mostrarSeccion(layoutNoticias)
                    if (!noticiasLoaded) cargarNoticias()
                    true
                }
                R.id.nav_videos -> {
                    mostrarHeaderDual()
                    mostrarSeccion(layoutVideos)
                    if (!videosLoaded) cargarVideos()
                    true
                }
                R.id.nav_revistas -> {
                    mostrarHeaderDual()
                    mostrarSeccion(layoutRevistas)
                    if (!revistasLoaded) cargarRevistas()
                    true
                }
                else -> false
            }
        }
    }

    private fun mostrarHeaderNoticias() {
        headerSingleLayout.visibility = View.VISIBLE
        headerDualLayout.visibility = View.GONE
    }

    private fun mostrarHeaderDual() {
        headerSingleLayout.visibility = View.GONE
        headerDualLayout.visibility = View.VISIBLE
    }

    private fun mostrarSeccion(layoutActivo: View) {
        layoutNoticias.visibility = View.GONE
        layoutVideos.visibility = View.GONE
        layoutRevistas.visibility = View.GONE
        layoutActivo.visibility = View.VISIBLE
    }

    private fun cargarNoticias() {
        pbNoticias.visibility = View.VISIBLE
        txtErrorNoticias.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val noticias = SupabaseManager.client
                    .from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                pbNoticias.visibility = View.GONE
                noticiasLoaded = true

                val adapter = NoticiaAdapter(this@MainActivity, noticias)
                lvNoticias.adapter = adapter

                lvNoticias.setOnItemClickListener { _, _, position, _ ->
                    if (position < noticias.size) {
                        UrlUtils.abrirEnlace(this@MainActivity, noticias[position].enlaceUrl)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                pbNoticias.visibility = View.GONE
                txtErrorNoticias.visibility = View.VISIBLE
                Toast.makeText(this@MainActivity, "Error al cargar noticias: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun cargarVideos() {
        pbVideos.visibility = View.VISIBLE
        txtErrorVideos.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val videos = SupabaseManager.client
                    .from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<VideoYoutube>()

                pbVideos.visibility = View.GONE
                videosLoaded = true

                val adapter = VideoAdapter(this@MainActivity, videos)
                lvVideos.adapter = adapter

                lvVideos.setOnItemClickListener { _, _, position, _ ->
                    if (position < videos.size) {
                        UrlUtils.abrirEnlace(this@MainActivity, videos[position].enlaceUrl)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                pbVideos.visibility = View.GONE
                txtErrorVideos.visibility = View.VISIBLE
                Toast.makeText(this@MainActivity, "Error al cargar videos: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun cargarRevistas() {
        pbRevistas.visibility = View.VISIBLE
        txtErrorRevistas.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val revistas = SupabaseManager.client
                    .from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                pbRevistas.visibility = View.GONE
                revistasLoaded = true

                val adapter = RevistaAdapter(this@MainActivity, revistas)
                lvRevistas.adapter = adapter

                lvRevistas.setOnItemClickListener { _, _, position, _ ->
                    if (position < revistas.size) {
                        UrlUtils.abrirEnlace(this@MainActivity, revistas[position].enlaceUrl)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                pbRevistas.visibility = View.GONE
                txtErrorRevistas.visibility = View.VISIBLE
                Toast.makeText(this@MainActivity, "Error al cargar revistas: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
