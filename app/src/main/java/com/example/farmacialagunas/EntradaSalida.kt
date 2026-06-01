package com.example.farmacialagunas

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class EntradaSalida : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper
    private var tipoMovimientoSeleccionado = "Salida"

    // Listas para almacenar los nombres de medicamentos y proveedores de la BD
    private var listaMedicamentos = mutableListOf<String>()
    private var listaProveedores = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Vinculamos el XML que me enviaste
        setContentView(R.layout.activity_entrada_salida)

        dbHelper = FarmaciaDbHelper(this)

        // Cargar datos de demostración si la base está vacía
        inicializarDatosDePrueba()

        // 1. VINCULAR VISTAS EXACTAMENTE COMO ESTÁN EN EL XML
        val btnVolver = findViewById<ImageView>(R.id.btn_volver)
        val btnEntrada = findViewById<TextView>(R.id.btn_entrada)
        val btnSalida = findViewById<TextView>(R.id.btn_salida)

        val etMedicamento = findViewById<AutoCompleteTextView>(R.id.et_medicamento)
        val etCantidad = findViewById<EditText>(R.id.et_cantidad)
        val btnScan = findViewById<ImageView>(R.id.btn_scan) // NUEVO EN XML
        val etLote = findViewById<EditText>(R.id.et_lote)
        val etFecha = findViewById<EditText>(R.id.et_fecha)

        val tvProveedor = findViewById<TextView>(R.id.tv_proveedor)
        val btnNuevoProveedor = findViewById<TextView>(R.id.btn_nuevo_proveedor) // NUEVO EN XML

        val btnConfirmar = findViewById<Button>(R.id.btn_confirmar)
        val btnCancelar = findViewById<Button>(R.id.btn_cancelar)

        // Cargar datos dinámicos desde SQLite a las listas
        cargarDatosDesdeBaseDeDatos()

        // 2. CONFIGURAR AUTOCOMPLETE PARA MEDICAMENTOS
        val adapterMedicamentos = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, listaMedicamentos)
        etMedicamento.setAdapter(adapterMedicamentos)

        // --- NUEVA CONFIGURACIÓN PARA EL AUTOCOMPLETE ---
        // 1. Mostrar sugerencias desde la primera letra escrita
        etMedicamento.threshold = 1

        // 2. Mostrar la lista completa inmediatamente al tocar la caja de texto
        etMedicamento.setOnClickListener {
            if (listaMedicamentos.isNotEmpty()) {
                etMedicamento.showDropDown()
            }
        }

        // 3. Mostrar la lista si el usuario navega hacia el campo usando el botón de "Siguiente" del teclado
        etMedicamento.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && listaMedicamentos.isNotEmpty()) {
                etMedicamento.showDropDown()
            }
        }

        // 3. ACCIONES PARA BOTONES DE RETROCESO
        btnVolver.setOnClickListener { finish() }
        btnCancelar.setOnClickListener { finish() }

        // 4. CONTROL DINÁMICO DE TIPO DE MOVIMIENTO (ENTRADA / SALIDA)
        btnEntrada.setOnClickListener {
            tipoMovimientoSeleccionado = "Entrada"
            btnEntrada.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnEntrada.setTextColor(Color.parseColor("#2ECC71")) // Texto verde para destacar

            btnSalida.setBackgroundColor(Color.parseColor("#E5E7EB"))
            btnSalida.setTextColor(Color.parseColor("#6B7280"))
        }

        btnSalida.setOnClickListener {
            tipoMovimientoSeleccionado = "Salida"
            btnSalida.setBackgroundColor(Color.parseColor("#EF4444")) // Fondo Rojo
            btnSalida.setTextColor(Color.parseColor("#FFFFFF"))

            btnEntrada.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnEntrada.setTextColor(Color.parseColor("#6B7280"))
        }

        // 5. SELECTOR DE FECHA DINÁMICO (DATE PICKER)
        etFecha.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val fechaFormateada = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                etFecha.setText(fechaFormateada)
            }, year, month, day)

            datePickerDialog.show()
        }

        // 6. SELECTOR DE PROVEEDORES DESDE SQLITE
        tvProveedor.setOnClickListener {
            if (listaProveedores.isEmpty()) {
                Toast.makeText(this, "No hay proveedores registrados", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val proveedoresArray = listaProveedores.toTypedArray()
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Seleccionar Proveedor")
            builder.setItems(proveedoresArray) { _, position ->
                val proveedorSeleccionado = proveedoresArray[position]
                tvProveedor.text = proveedorSeleccionado
                tvProveedor.setTextColor(Color.parseColor("#111827"))
            }
            builder.show()
        }

        // --- BOTONES NUEVOS DEL XML (Pendientes de implementar su lógica final) ---
        btnScan.setOnClickListener {
            Toast.makeText(this, "Función de cámara/escáner próximamente", Toast.LENGTH_SHORT).show()
        }

        btnNuevoProveedor.setOnClickListener {
            Toast.makeText(this, "Redirigir a pantalla de Nuevo Proveedor", Toast.LENGTH_SHORT).show()
            // Aquí en el futuro pueden hacer un Intent para abrir la Activity de agregar proveedor
        }

        // 7. BOTÓN CONFIRMAR: VALIDACIÓN Y GUARDADO
        btnConfirmar.setOnClickListener {
            val medNombre = etMedicamento.text.toString().trim()
            val cantidadStr = etCantidad.text.toString().trim()
            val loteStr = etLote.text.toString().trim()
            val fechaStr = etFecha.text.toString().trim()
            val proveedorStr = tvProveedor.text.toString()

            // Validaciones
            if (medNombre.isEmpty() || cantidadStr.isEmpty() || loteStr.isEmpty() || fechaStr.isEmpty() || proveedorStr == "Seleccionar proveedor...") {
                Toast.makeText(this, "Por favor complete todos los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cantidad = cantidadStr.toInt()

            // Llamada a la base de datos
            val resultado = dbHelper.registrarMovimiento(medNombre, tipoMovimientoSeleccionado, cantidad, loteStr, fechaStr)

            if (resultado != -1L) {
                Toast.makeText(this, "Movimiento de $tipoMovimientoSeleccionado guardado", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Error al registrar movimiento", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarDatosDesdeBaseDeDatos() {
        listaMedicamentos.clear()
        listaProveedores.clear()

        val cursorMed = dbHelper.obtenerTodosLosMedicamentos()
        if (cursorMed.moveToFirst()) {
            do {
                val nombre = cursorMed.getString(cursorMed.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_NOMBRE))
                listaMedicamentos.add(nombre)
            } while (cursorMed.moveToNext())
        }
        cursorMed.close()

        val cursorProv = dbHelper.obtenerTodosLosProveedores()
        if (cursorProv.moveToFirst()) {
            do {
                val nombre = cursorProv.getString(cursorProv.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_NOMBRE))
                listaProveedores.add(nombre)
            } while (cursorProv.moveToNext())
        }
        cursorProv.close()
    }

    private fun inicializarDatosDePrueba() {
        val cursorMed = dbHelper.obtenerTodosLosMedicamentos()
        if (cursorMed.count == 0) {
            dbHelper.insertarMedicamento("Amlodipino Teva 5mg", "Amlodipino", 25, "LOTE123", "12/08/2026")
            dbHelper.insertarMedicamento("Paracetamol 500mg", "Paracetamol", 100, "LOTE554", "18/02/2027")
        }
        cursorMed.close()

        val cursorProv = dbHelper.obtenerTodosLosProveedores()
        if (cursorProv.count == 0) {
            dbHelper.insertarProveedor("Distribuidora Farmacéutica Central", "Mayorista", "2233-4455", "contacto@dfc.com", "Av. Central 123", "Activo")
            dbHelper.insertarProveedor("Laboratorios Lagunas S.A.", "Fabricante", "2665-9988", "ventas@lagunas.com", "Zona Industrial Norte", "Activo")
        }
        cursorProv.close()
    }
}