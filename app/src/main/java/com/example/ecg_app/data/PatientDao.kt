package com.example.ecg_app.data
import androidx.room.*

@Dao
interface PatientDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(patient: Patient): Long

    @Update
    suspend fun update(patient: Patient)

    @Query("SELECT * FROM patients WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): Patient?

    @Query("SELECT * FROM patients WHERE email = :email AND password = :password LIMIT 1")
    suspend fun getByEmailAndPassword(email: String, password: String): Patient?

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Patient?
}
