package com.example.semana6_1_room.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.semana6_1_room.model.beans.Student
import com.example.semana6_1_room.model.db.AppDataBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class UserViewModel(): ViewModel(){
    /**
     * List of students retrieved from the database
     * @param studentList: MutableList<Student> - List of students retrieved from the database
     * */
    var studentList: MutableList<Student> by mutableStateOf(arrayListOf())

    /**
     * Call the insertStudent method from the StudentDAO to insert a new student into the database
     * @param context: Context - Context of the application
     * @param student: Student - Student object to be inserted into the database
     * */
    fun insertStudent(context: Context, student: Student){
        var appDB : AppDataBase = AppDataBase.getDatabase(context)
        GlobalScope.launch(Dispatchers.IO) {
            appDB.studentDAO().insertStudent(student)
        }
    }

    /**
     * Show all students from the database and update the studentList variable
     * @param context: Context - Context of the application
     * */
    fun listStudents(context: Context){
        var appDB : AppDataBase = AppDataBase.getDatabase(context)
        GlobalScope.launch(Dispatchers.IO) {
            studentList = appDB.studentDAO().listStudents().toMutableList()
        }
    }
}