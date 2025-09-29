package com.example.semana6_1_room.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.semana6_1_room.model.beans.Student

@Dao
interface StudentDAO {

    @Query("select * from student")
    fun listStudents(): List<Student>

    @Insert
    fun insertStudent(student: Student)

    @Delete
    fun deleteStudent(student: Student)

    @Update
    fun updateStudent(student: Student)
}