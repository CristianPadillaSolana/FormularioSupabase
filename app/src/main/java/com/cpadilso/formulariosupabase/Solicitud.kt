package com.cpadilso.formulariosupabase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Solicitud(
    val id: Long = 0,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val prioridad: Int,
    val email: String,
    @SerialName("created_at")
    val createdAt: String = ""
)
