package com.example.noticias_uteq

import com.example.noticias_uteq.models.Noticia
import com.example.noticias_uteq.models.Revista
import com.example.noticias_uteq.models.VideoYoutube
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {

    private val supabaseUrl = "https://tdwmayyfkybfzxjavxkw.supabase.co"
    private val supabaseKey = "sb_secret_-0EsMYGHxxDkM9wYwt1MKw_2pm3t1Ww"

    private val client = createSupabaseClient(supabaseUrl, supabaseKey) {
        install(Postgrest)
    }

    @Test
    fun testNoticiasModelMapping() = runBlocking {
        val noticias = client.from("noticias").select {
            order("fecha_publicacion", Order.DESCENDING)
            limit(10)
        }.decodeList<Noticia>()

        assertFalse("Noticias list should not be empty", noticias.isEmpty())
        val first = noticias.first()
        assertNotNull("Fecha should not be null", first.fecha_publicacion)
        assertFalse("Enlace URL should not be blank", first.enlaceUrl.isBlank())
        assertFalse("Titular text should not be blank", first.titularTexto.isBlank())
    }

    @Test
    fun testVideosModelMapping() = runBlocking {
        val videos = client.from("videos_youtube").select {
            order("fecha_publicacion", Order.DESCENDING)
            limit(10)
        }.decodeList<VideoYoutube>()

        assertFalse("Videos list should not be empty", videos.isEmpty())
        val first = videos.first()
        assertNotNull("Fecha should not be null", first.fecha_publicacion)
        assertFalse("Enlace URL should not be blank", first.enlaceUrl.isBlank())
        assertFalse("Titulo should not be blank", first.titulo.orEmpty().isBlank())
    }

    @Test
    fun testRevistasModelMapping() = runBlocking {
        val revistas = client.from("revistas").select {
            order("anio", Order.DESCENDING)
            order("mes", Order.DESCENDING)
            limit(10)
        }.decodeList<Revista>()

        assertFalse("Revistas list should not be empty", revistas.isEmpty())
        val first = revistas.first()
        assertNotNull("Anio should not be null", first.anio)
        assertFalse("Enlace URL should not be blank", first.enlaceUrl.isBlank())
        assertFalse("Mes text should not be blank", first.mesTexto.isBlank())
    }
}
