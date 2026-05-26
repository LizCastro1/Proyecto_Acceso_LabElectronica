package com.example.proyecto_acceso_labelectronica

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "Laboratorio.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("""
            CREATE TABLE clase (
                id_clase INTEGER PRIMARY KEY AUTOINCREMENT,
                materia TEXT,
                docente TEXT,
                grupo TEXT,
                carrera TEXT,
                tipo_clase TEXT,
                hora_entrada TEXT,
                hora_salida TEXT,
                fecha TEXT
            )
        """)
        db?.execSQL("""
            CREATE TABLE registro (
                id_registro INTEGER PRIMARY KEY AUTOINCREMENT,
                id_clase INTEGER,
                num_control TEXT,
                nombre TEXT,
                hora_registro TEXT,
                FOREIGN KEY(id_clase) REFERENCES clase(id_clase)
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS registro")
        db?.execSQL("DROP TABLE IF EXISTS clase")
        onCreate(db)
    }

    // Insertar clase
    fun insertarClase(materia: String, docente: String, grupo: String,
                      carrera: String, tipo: String, horaE: String,
                      horaS: String, fecha: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("materia", materia)
            put("docente", docente)
            put("grupo", grupo)
            put("carrera", carrera)
            put("tipo_clase", tipo)
            put("hora_entrada", horaE)
            put("hora_salida", horaS)
            put("fecha", fecha)
        }
        return db.insert("clase", null, values)
    }

    // Insertar alumno
    fun insertarAlumno(idClase: Long, numControl: String, nombre: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id_clase", idClase)
            put("num_control", numControl)
            put("nombre", nombre)
            put("hora_registro", java.text.SimpleDateFormat(
                "hh:mm:ss a", java.util.Locale.getDefault()
            ).format(java.util.Date()))
        }
        return db.insert("registro", null, values) != -1L
    }

    // Consultar alumnos de una clase
    fun consultarAlumnos(idClase: Long): Cursor {
        val db = this.readableDatabase
        return db.rawQuery(
            "SELECT * FROM registro WHERE id_clase = ? ORDER BY hora_registro ASC",
            arrayOf(idClase.toString())
        )
    }

    // Consultar clases por fecha
    fun consultarClasesPorFecha(fecha: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery(
            "SELECT * FROM clase WHERE fecha = ? ORDER BY id_clase ASC",
            arrayOf(fecha)
        )
    }

    // Verificar si alumno ya está registrado en la clase
    fun alumnoYaRegistrado(idClase: Long, numControl: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT id_registro FROM registro WHERE id_clase = ? AND num_control = ?",
            arrayOf(idClase.toString(), numControl)
        )
        val existe = cursor.moveToFirst()
        cursor.close()
        return existe
    }
}