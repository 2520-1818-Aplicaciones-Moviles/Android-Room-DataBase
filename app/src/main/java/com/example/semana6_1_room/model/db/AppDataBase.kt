package com.example.semana6_1_room.model.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.semana6_1_room.model.beans.Student
import com.example.semana6_1_room.model.dao.StudentDAO

@Database(entities = [Student::class], version = 1)
abstract class AppDataBase: RoomDatabase() {
    /**
     * Why is abstract?
     * Room will generate the implementation of this class for us.
     * This is done at compile time, so we don't have to write the boilerplate code
     * to create the database and the tables.
     * */
    abstract fun studentDAO(): StudentDAO

    /**
     * Singleton pattern to prevent multiple instances of the database
     * opening at the same time.
     * We use the @Volatile annotation to ensure that the instance is always
     * up to date and the same to all execution threads.
     * We use the synchronized block to ensure that only one thread can
     * access the database at a time.
     * */
    companion object {
        @Volatile
        private var INSTACE: AppDataBase? = null

        fun getDatabase(context: Context): AppDataBase {
            val tempInstance = INSTACE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "app_database"
                ).build()
                INSTACE = instance
                return instance
            }
        }
    }
}