package com.example.ecg_app.repository

import com.example.ecg_app.data.Patient
import com.example.ecg_app.data.PatientDao

class PatientRepository(private val dao: PatientDao) {
    suspend fun insert(patient: Patient): Long = dao.insert(patient)
    suspend fun update(patient: Patient) = dao.update(patient)
    suspend fun getByEmail(email: String): Patient? = dao.getByEmail(email)
    suspend fun login(email: String, password: String): Patient? = dao.getByEmailAndPassword(email, password)
    suspend fun getById(id: Int): Patient? = dao.getById(id)
}