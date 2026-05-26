package com.example.proyecto_acceso_labelectronica

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.*

class HistorialFragment : Fragment() {

    private lateinit var db: DBHelper
    private lateinit var txtFechaHistorial: EditText
    private lateinit var btnBuscar: Button
    private lateinit var txtResultadoHistorial: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_historial, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DBHelper(requireContext())

        txtFechaHistorial      = view.findViewById(R.id.txtFechaHistorial)
        btnBuscar              = view.findViewById(R.id.btnBuscar)
        txtResultadoHistorial  = view.findViewById(R.id.txtResultadoHistorial)

        // Fecha de hoy por defecto
        val calendar = Calendar.getInstance()
        actualizarFecha(calendar)

        txtFechaHistorial.setOnClickListener {
            DatePickerDialog(requireContext(), { _, y, m, d ->
                calendar.set(y, m, d)
                actualizarFecha(calendar)
            },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnBuscar.setOnClickListener { buscarHistorial() }

        // Cargar el día de hoy al abrir
        buscarHistorial()
    }

    private fun actualizarFecha(cal: Calendar) {
        val fecha = "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        txtFechaHistorial.setText(fecha)
    }

    private fun buscarHistorial() {
        val fecha = txtFechaHistorial.text.toString().trim()
        val cursorClases = db.consultarClasesPorFecha(fecha)
        val sb = StringBuilder()
        var numClase = 0

        while (cursorClases.moveToNext()) {
            numClase++
            val idClase  = cursorClases.getLong(0)
            val materia  = cursorClases.getString(1)
            val docente  = cursorClases.getString(2)
            val grupo    = cursorClases.getString(3)
            val carrera  = cursorClases.getString(4)
            val tipo     = cursorClases.getString(5)
            val horaE    = cursorClases.getString(6)
            val horaS    = cursorClases.getString(7)

            sb.append("━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("CLASE $numClase — $materia\n")
            sb.append("━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("Docente:  $docente\n")
            sb.append("Grupo:    $grupo\n")
            sb.append("Carrera:  $carrera\n")
            sb.append("Tipo:     $tipo\n")
            sb.append("Horario:  $horaE — $horaS\n\n")

            // Alumnos de esta clase
            val cursorAlumnos = db.consultarAlumnos(idClase)
            var numAlumno = 0

            if (!cursorAlumnos.moveToFirst()) {
                sb.append("  Sin alumnos registrados.\n\n")
            } else {
                sb.append("  ALUMNOS:\n")
                do {
                    numAlumno++
                    sb.append("  $numAlumno. ${cursorAlumnos.getString(3)}\n")
                    sb.append("     N° Control: ${cursorAlumnos.getString(2)}\n")
                    sb.append("     Hora: ${cursorAlumnos.getString(4)}\n")
                } while (cursorAlumnos.moveToNext())
                sb.append("\n  Total: $numAlumno alumno${if (numAlumno != 1) "s" else ""}\n\n")
            }
            cursorAlumnos.close()
        }
        cursorClases.close()

        txtResultadoHistorial.text = if (sb.isEmpty())
            "No hay clases registradas para esta fecha."
        else
            sb.toString()
    }
}