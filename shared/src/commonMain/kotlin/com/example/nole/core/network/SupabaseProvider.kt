package com.example.nole.core.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

// CLASE QUE CENTRALIZA LA CONEXIÓN Y CONFIGURACIÓN DEL CLIENTE DE SUPABASE PARA TODA LA APP
class SupabaseProvider {

    // URL DEL PROYECTO Y CLAVE PÚBLICA ANON PARA CONECTAR CON LA BASE DE DATOS REMOTA
    val URL = "https://hdicbxtrvbzqspobeeuo.supabase.co"
    val ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImhkaWNieHRydmJ6cXNwb2JlZXVvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTQ4MjcwMjEsImV4cCI6MjExMDQwMzAyMX0.T6UMO0BmhIvMwNJ9hanubfxCRe5gFwmgcZvGddKCCxQ"

    // SE INICIALIZA EL CLIENTE DE SUPABASE CON LOS MÓDULOS QUE NECESITAMOS:
    // - POSTGREST: PARA HACER CONSULTAS REST (LOGIN, REGISTRO, CATÁLOGO Y COMPRAS)
    // - REALTIME: PARA ESCUCHAR MENSAJES NUEVOS EN EL CHAT EN TIEMPO REAL POR WEBSOCKET
    val client = createSupabaseClient(
        supabaseUrl = URL.trim(),
        supabaseKey = ANON_KEY.trim(),
    ) {
        install(Postgrest)
        install(Realtime)
    }
}
