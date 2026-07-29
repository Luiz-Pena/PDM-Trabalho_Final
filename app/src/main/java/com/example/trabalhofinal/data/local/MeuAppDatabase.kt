package com.example.trabalhofinal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExercicioEntity::class,
        TreinoEntity::class,
        ItemTreinoEntity::class,
        SerieEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MeuAppDatabase : RoomDatabase() {
    abstract fun exercicioDao(): ExercicioDao
    abstract fun treinoDao(): TreinoDao
    abstract fun itemTreinoDao(): ItemTreinoDao
    abstract fun serieDao(): SerieDao

    companion object {
        @Volatile
        private var INSTANCE: MeuAppDatabase? = null

        fun getDatabase(context: Context): MeuAppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MeuAppDatabase::class.java,
                    "trabalho_final_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}