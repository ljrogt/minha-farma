package com.farmacia.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Lembrete
import com.farmacia.app.model.Remedio

@Database(
    entities = [Remedio::class, Dose::class, Lembrete::class],
    version = 4,
    exportSchema = false
)
abstract class FarmaciaDatabase : RoomDatabase() {
    abstract fun remedioDao(): RemedioDao
    abstract fun doseDao(): DoseDao
    abstract fun lembreteDao(): LembreteDao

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

        fun instance(): FarmaciaDatabase {
            return INSTANCE
                ?: throw IllegalStateException("FarmaciaDatabase.init() precisa ser chamado na MainActivity.")
        }

        fun dao(): RemedioDao = instance().remedioDao()
    }
}
