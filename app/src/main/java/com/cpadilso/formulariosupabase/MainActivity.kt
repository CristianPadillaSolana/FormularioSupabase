package com.cpadilso.formulariosupabase

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {


    private val supabase = createSupabaseClient(
        supabaseUrl = "https://xurgcshcpnixksjqnldc.supabase.co",
        supabaseKey = "sb_publishable_xlT7Gmf-sfrTh8AHXfDJkQ_Y4yBQm8w"
    ) {
        install(Postgrest)
    }

    private var enviando = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etTitulo     = findViewById<EditText>(R.id.titulo)
        val etDescripcion = findViewById<EditText>(R.id.descripcion)
        val etCategoria  = findViewById<EditText>(R.id.categoria)
        val etPrioridad  = findViewById<EditText>(R.id.prioridad)
        val etEmail      = findViewById<EditText>(R.id.email)
        val btn          = findViewById<Button>(R.id.btnEnviar)
        val tvEstado     = findViewById<TextView>(R.id.estado)
        val lista        = findViewById<ListView>(R.id.lista)


        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                btn.isEnabled = formularioValido(
                    etTitulo.text.toString(),
                    etDescripcion.text.toString(),
                    etPrioridad.text.toString(),
                    etEmail.text.toString()
                )
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }


        etTitulo.addTextChangedListener(watcher)
        etDescripcion.addTextChangedListener(watcher)
        etPrioridad.addTextChangedListener(watcher)
        etEmail.addTextChangedListener(watcher)


        btn.setOnClickListener {
            if (enviando) return@setOnClickListener  // evitar doble envío

            val t = etTitulo.text.toString().trim()
            val d = etDescripcion.text.toString().trim()
            val c = etCategoria.text.toString().trim()
            val p = etPrioridad.text.toString().trim()
            val e = etEmail.text.toString().trim()

            enviando = true
            btn.isEnabled = false
            tvEstado.text = "Enviando..."

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    supabase.postgrest["solicitudes"].insert(
                        Solicitud(
                            titulo = t,
                            descripcion = d,
                            categoria = c,
                            prioridad = p.toInt(),
                            email = e
                        )
                    )

                    withContext(Dispatchers.Main) {
                        tvEstado.text = "Guardado correctamente"
                        // Limpiar campos
                        etTitulo.text.clear()
                        etDescripcion.text.clear()
                        etCategoria.text.clear()
                        etPrioridad.text.clear()
                        etEmail.text.clear()
                        enviando = false
                        btn.isEnabled = false
                        cargarDatos(lista, tvEstado)
                    }

                } catch (ex: Exception) {
                    withContext(Dispatchers.Main) {
                        tvEstado.text = "Error de red/permisos. Pulsa Enviar para reintentar."
                        enviando = false
                        btn.isEnabled = true  // permite reintentar manualmente
                    }
                }
            }
        }

        cargarDatos(lista, tvEstado)
    }

    private fun formularioValido(t: String, d: String, p: String, e: String): Boolean {
        if (t.length < 5 || t.length > 60) return false
        if (d.length < 20 || d.length > 500) return false
        if (p.toIntOrNull() !in 1..5) return false
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) return false
        return true
    }


    private fun cargarDatos(lista: ListView, tvEstado: TextView) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val datos = supabase.postgrest["solicitudes"]
                    .select {
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Solicitud>()

                val textos = datos.map { s ->
                    "[P${s.prioridad}] ${s.titulo} — ${s.email}"
                }

                withContext(Dispatchers.Main) {
                    lista.adapter = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_list_item_1,
                        textos
                    )
                }

            } catch (ex: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Error cargando lista",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
