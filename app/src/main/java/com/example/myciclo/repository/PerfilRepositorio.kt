package com.example.myciclo.repository

import android.content.ContentValues
import android.content.Context
import com.example.myciclo.data.MyCicloDbHelper
import com.example.myciclo.data.model.UsuarioPerfil

class PerfilRepositorio(context: Context) {
    private val dbHelper = MyCicloDbHelper.obtener(context)

    fun guardarPerfil(perfil: UsuarioPerfil) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("nombre", perfil.nombre)
            put("apellido", perfil.apellido)
            put("correo", perfil.correo)
            put("objetivo_principal", perfil.objetivoPrincipal)
            put("duracion_promedio_ciclo", perfil.duracionPromedioCiclo)
            put("observaciones", perfil.observaciones)
            put("onboarding_completado", if (perfil.onboardingCompletado) 1 else 0)
        }

        db.delete(MyCicloDbHelper.TABLA_USUARIO, null, null)
        db.insert(MyCicloDbHelper.TABLA_USUARIO, null, values)
    }

    fun obtenerPerfil(): UsuarioPerfil {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MyCicloDbHelper.TABLA_USUARIO,
            null, null, null, null, null, null
        )

        var perfil = UsuarioPerfil()

        if (cursor.moveToFirst()) {
            val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
            val apellido = cursor.getString(cursor.getColumnIndexOrThrow("apellido"))
            val correo = cursor.getString(cursor.getColumnIndexOrThrow("correo"))
            val objetivo = cursor.getString(cursor.getColumnIndexOrThrow("objetivo_principal"))
            val duracion = cursor.getString(cursor.getColumnIndexOrThrow("duracion_promedio_ciclo"))
            val observaciones = cursor.getString(cursor.getColumnIndexOrThrow("observaciones"))
            val completado = cursor.getInt(cursor.getColumnIndexOrThrow("onboarding_completado")) == 1

            perfil = UsuarioPerfil(
                nombre = nombre,
                apellido = apellido,
                correo = correo,
                objetivoPrincipal = objetivo ?: "",
                duracionPromedioCiclo = duracion ?: "",
                observaciones = observaciones ?: "",
                onboardingCompletado = completado
            )
        }
        cursor.close()
        return perfil
    }
}