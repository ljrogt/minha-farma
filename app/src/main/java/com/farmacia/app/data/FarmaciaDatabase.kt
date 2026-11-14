package com.farmacia.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.farmacia.app.model.Remedio

@Database(
    entities = [Remedio::class],
    version = 1,
    exportSchema = false
)
abstract class FarmaciaDatabase : RoomDatabase() {
    abstract fun remedioDao(): RemedioDao

    companion object {
        @Volatile
        private var INSTANCE: FarmaciaDatabase? = null

        fun init(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        INSTANCE = Room.databaseBuilder(
                            context.applicationContext,
                            FarmaciaDatabase::class.java,
                            "farmacia_local.db"
                        )
                            .fallbackToDestructiveMigration()
                            .build()
                    }
                }
            }
        }

        fun dao(): RemedioDao {
            return INSTANCE?.remedioDao()
                ?: throw IllegalStateException("FarmaciaDatabase.init() precisa ser chamado na MainActivity.")
        }
    }
}
