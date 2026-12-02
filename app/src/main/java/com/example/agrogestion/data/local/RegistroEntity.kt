package com.example.agrogestion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros_terreno")
data class RegistroEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val predio: String,
    val ubicacion: String,
    val cuartel: String,
    val cultivo: String,
    val etapa: String,
    val ph: Double,
    val ec: Double,
    val nitrogeno: Double,
    val fosforo: Double,
    val potasio: Double,
    val calcio: Double,
    val magnesio: Double,
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Float? = null,
    val gpsDesdeSensor: Boolean = false,
    val fotoUri: String? = null,
    val observacionesFoliares: String,
    val recomendacion: String = "",
    val fechaMillis: Long,
    val sincronizado: Boolean = false,
    val pendienteEliminar: Boolean = false
)
