package com.example.proyecto_acceso_labelectronica

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import java.util.*

class InicioFragment : Fragment() {

    private lateinit var db: DBHelper
    private var idClaseActiva: Long = -1L

    private lateinit var txtMateria: EditText
    private lateinit var txtDocente: EditText
    private lateinit var txtGrupo: EditText
    private lateinit var txtCarrera: EditText
    private lateinit var spinnerTipo: Spinner
    private lateinit var txtHoraEntrada: EditText
    private lateinit var txtHoraSalida: EditText
    private lateinit var txtFecha: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var txtNumControl: EditText
    private lateinit var txtNombreAlumno: EditText
    private lateinit var btnRegistrarAlumno: Button
    private lateinit var txtListaAlumnos: TextView
    private lateinit var txtTotal: TextView
    private lateinit var btnFinalizarSesion: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_inicio, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DBHelper(requireContext())

        txtMateria       = view.findViewById(R.id.txtMateria)
        txtDocente       = view.findViewById(R.id.txtDocente)
        txtGrupo         = view.findViewById(R.id.txtGrupo)
        txtCarrera       = view.findViewById(R.id.txtCarrera)
        spinnerTipo      = view.findViewById(R.id.spinnerTipo)
        txtHoraEntrada   = view.findViewById(R.id.txtHoraEntrada)
        txtHoraSalida    = view.findViewById(R.id.txtHoraSalida)
        txtFecha         = view.findViewById(R.id.txtFecha)
        btnIniciarSesion = view.findViewById(R.id.btnIniciarSesion)
        txtNumControl    = view.findViewById(R.id.txtNumControl)
        txtNombreAlumno  = view.findViewById(R.id.txtNombreAlumno)
        btnRegistrarAlumno  = view.findViewById(R.id.btnRegistrarAlumno)
        txtListaAlumnos  = view.findViewById(R.id.txtListaAlumnos)
        txtTotal         = view.findViewById(R.id.txtTotal)
        btnFinalizarSesion  = view.findViewById(R.id.btnFinalizarSesion)

        // Spinner tipos de clase
        val tipos = arrayOf("Práctica", "Teoría", "Examen", "Taller", "Evento")
        spinnerTipo.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            tipos
        )

        // Selector de fecha
        val calendar = Calendar.getInstance()
        actualizarFecha(calendar)
        txtFecha.setOnClickListener {
            DatePickerDialog(requireContext(), { _, y, m, d ->
                calendar.set(y, m, d)
                actualizarFecha(calendar)
            },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnIniciarSesion.setOnClickListener { iniciarSesion() }
        btnRegistrarAlumno.setOnClickListener { registrarAlumno() }
        btnFinalizarSesion.setOnClickListener { finalizarSesion() }
    }

    private fun actualizarFecha(cal: Calendar) {
        val fecha = "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        txtFecha.setText(fecha)
    }

    private fun iniciarSesion() {
        val materia  = txtMateria.text.toString().trim()
        val docente  = txtDocente.text.toString().trim()
        val grupo    = txtGrupo.text.toString().trim()
        val carrera  = txtCarrera.text.toString().trim()
        val tipo     = spinnerTipo.selectedItem.toString()
        val horaE    = txtHoraEntrada.text.toString().trim()
        val horaS    = txtHoraSalida.text.toString().trim()
        val fecha    = txtFecha.text.toString().trim()

        if (materia.isEmpty() || docente.isEmpty() || grupo.isEmpty() ||
            carrera.isEmpty() || horaE.isEmpty() || horaS.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        idClaseActiva = db.insertarClase(materia, docente, grupo, carrera, tipo, horaE, horaS, fecha)

        if (idClaseActiva != -1L) {
            Toast.makeText(requireContext(), "✅ Sesión iniciada", Toast.LENGTH_SHORT).show()
            btnIniciarSesion.isEnabled = false
            btnIniciarSesion.text = "SESIÓN ACTIVA"
        } else {
            Toast.makeText(requireContext(), "❌ Error al iniciar sesión", Toast.LENGTH_SHORT).show()
        }
    }

    private fun registrarAlumno() {
        if (idClaseActiva == -1L) {
            Toast.makeText(requireContext(), "Primero inicia una sesión", Toast.LENGTH_SHORT).show()
            return
        }

        val numControl = txtNumControl.text.toString().trim()
        val nombre     = txtNombreAlumno.text.toString().trim()

        if (numControl.isEmpty() || nombre.isEmpty()) {
            Toast.makeText(requireContext(), "Completa número de control y nombre", Toast.LENGTH_SHORT).show()
            return
        }

        if (db.alumnoYaRegistrado(idClaseActiva, numControl)) {
            Toast.makeText(requireContext(), "⚠️ Alumno ya registrado en esta sesión", Toast.LENGTH_SHORT).show()
            return
        }

        val ok = db.insertarAlumno(idClaseActiva, numControl, nombre)
        if (ok) {
            Toast.makeText(requireContext(), "✅ Alumno registrado", Toast.LENGTH_SHORT).show()
            txtNumControl.setText("")
            txtNombreAlumno.setText("")
            mostrarAlumnos()
        } else {
            Toast.makeText(requireContext(), "❌ Error al registrar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarAlumnos() {
        if (idClaseActiva == -1L) return

        val cursor = db.consultarAlumnos(idClaseActiva)
        val sb = StringBuilder()
        var count = 0

        while (cursor.moveToNext()) {
            count++
            sb.append("$count. ${cursor.getString(3)}\n")
            sb.append("   N° Control: ${cursor.getString(2)}\n")
            sb.append("   Hora: ${cursor.getString(4)}\n")
            sb.append("─────────────────\n")
        }
        cursor.close()

        txtListaAlumnos.text = if (sb.isEmpty()) "Sin alumnos registrados." else sb.toString()
        txtTotal.text = "Total: $count alumno${if (count != 1) "s" else ""}"
    }

    private fun finalizarSesion() {
        if (idClaseActiva == -1L) {
            Toast.makeText(requireContext(), "No hay sesión activa", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Finalizar Sesión")
            .setMessage("¿Deseas finalizar la sesión actual? Los datos quedarán guardados.")
            .setPositiveButton("Sí") { _, _ ->
                val total = txtTotal.text
                idClaseActiva = -1L
                txtListaAlumnos.text = ""
                txtTotal.text = "Total: 0 alumnos"
                txtMateria.setText(""); txtDocente.setText("")
                txtGrupo.setText(""); txtCarrera.setText("")
                txtHoraEntrada.setText(""); txtHoraSalida.setText("")
                spinnerTipo.setSelection(0)
                btnIniciarSesion.isEnabled = true
                btnIniciarSesion.text = "INICIAR SESIÓN"
                Toast.makeText(requireContext(), "Sesión finalizada — $total", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}