package com.example.farmacialagunas


import android.database.Cursor
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InventarioActivity : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper
    private lateinit var adapter: MedicamentoAdapter
    private lateinit var rvInventario: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventario)

        dbHelper = FarmaciaDbHelper(this)

        // Inicializar datos falsos si la BD está vacía solo para pruebas
        inyectarDatosDemostracion()

        // Configurar RecyclerView
        rvInventario = findViewById(R.id.rv_inventario)
        rvInventario.layoutManager = LinearLayoutManager(this)

        // Inicializar el adaptador con una lista vacía temporalmente
        adapter = MedicamentoAdapter(emptyList())
        rvInventario.adapter = adapter

        // Cargar todos los medicamentos de SQLite al entrar de primeras
        consultarYMostrarMedicamentos("")

        // Enlazar la barra de búsqueda dinámica
        val etBuscarInventario = findViewById<EditText>(R.id.et_buscar_inventario)
        etBuscarInventario.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val textoBusqueda = s.toString().trim()
                // Ejecuta la consulta cada vez que cambia el texto escrito
                consultarYMostrarMedicamentos(textoBusqueda)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun consultarYMostrarMedicamentos(query: String) {
        val listaDeBD = mutableListOf<Medicamento>()

        // Usar los métodos del FarmaciaDbHelper (Java)
        val cursor: Cursor = if (query.isEmpty()) {
            dbHelper.obtenerTodosLosMedicamentos()
        } else {
            dbHelper.buscarMedicamentos(query)
        }

        // Mapear el contenido del cursor a nuestra lista de objetos Kotlin
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_ID))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_NOMBRE))
                val principio = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_PRINCIPIO))
                val stock = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_STOCK))
                val lote = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_LOTE))
                val vencimiento = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_VENCIMIENTO))

                listaDeBD.add(Medicamento(id, nombre, principio, stock, lote, vencimiento))
            } while (cursor.moveToNext())
        }
        cursor.close()

        // Entregar la lista actualizada al adaptador del RecyclerView para que pinte los cambios
        adapter.actualizarLista(listaDeBD)
    }

    private fun inyectarDatosDemostracion() {
        val cursor = dbHelper.obtenerTodosLosMedicamentos()
        if (cursor.count == 0) {
            dbHelper.insertarMedicamento("Amlodipino Teva 5mg", "Amlodipino", 25, "LOTE123", "12/08/2026")
            dbHelper.insertarMedicamento("Paracetamol Genfar 500mg", "Paracetamol", 150, "LOTE998", "30/11/2027")
            dbHelper.insertarMedicamento("Ibuprofeno Mk 400mg", "Ibuprofeno", 80, "LOTE404", "15/01/2026")
        }
        cursor.close()
    }
}