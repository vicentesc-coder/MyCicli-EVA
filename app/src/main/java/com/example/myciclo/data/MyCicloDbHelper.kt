package com.example.myciclo.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyCicloDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NOMBRE_DB, null, VERSION_DB) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA_CICLO (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fecha_inicio TEXT NOT NULL,
                duracion_ciclo INTEGER NOT NULL DEFAULT 28,
                duracion_periodo INTEGER NOT NULL DEFAULT 5
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLA_FOTO_EVA (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fecha TEXT NOT NULL,
                ruta TEXT NOT NULL,
                creado_en INTEGER NOT NULL,
                patron TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLA_PREFERENCIA (
                clave TEXT PRIMARY KEY,
                valor TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLA_USUARIO(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                apellido TEXT NOT NULL,
                correo TEXT NOT NULL,
                objetivo_principal TEXT,
                duracion_promedio_ciclo TEXT,
                observaciones TEXT,
                onboarding_completado INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLA_FOTO_EVA ADD COLUMN patron TEXT")
        }

        if (oldVersion < 3) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLA_USUARIO (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    apellido TEXT NOT NULL,
                    correo TEXT NOT NULL,
                    objetivo_principal TEXT,
                    duracion_promedio_ciclo TEXT,
                    observaciones TEXT,
                    onboarding_completado INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    companion object {
        const val NOMBRE_DB = "myciclo.db"
        private const val VERSION_DB = 3

        const val TABLA_CICLO = "ciclo"
        const val TABLA_FOTO_EVA = "foto_eva"
        const val TABLA_PREFERENCIA = "preferencia"
        const val TABLA_USUARIO = "usuario"

        @Volatile
        private var instancia: MyCicloDbHelper? = null

        fun obtener(context: Context): MyCicloDbHelper =
            instancia ?: synchronized(this) {
                instancia ?: MyCicloDbHelper(context).also { instancia = it }
            }
    }
}
