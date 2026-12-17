package com.example.woundmanagement.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Indice di Barthel (Mahoney e Barthel, 1965). Stessa tabella e stesse colonne della
 * versione tolta con lo schema 11: i backup vecchi con la sezione "barthel" tornano
 * leggibili. Solo i punti scelti dall'operatore e la loro somma, nessuna categoria.
 */
@Entity(
    tableName = "barthel_assessments",
    foreignKeys = [ForeignKey(
        entity = PatientEntity::class,
        parentColumns = ["id"],
        childColumns = ["patientId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("patientId")]
)
data class BarthelAssessmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val alimentazione: Int,         // 0, 5, 10
    val bagno: Int,                 // 0, 5
    val igienePersonale: Int,       // 0, 5
    val vestirsi: Int,              // 0, 5, 10
    val continenzaIntestinale: Int, // 0, 5, 10
    val continenzaUrinaria: Int,    // 0, 5, 10
    val toilette: Int,              // 0, 5, 10
    val trasferimenti: Int,         // 0, 5, 10, 15
    val deambulazione: Int,         // 0, 5, 10, 15
    val scale: Int,                 // 0, 5, 10
    val totalScore: Int,            // 0-100
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
