package pk.baaki.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Customer::class, Due::class, Payment::class],
    version = 1,
    exportSchema = false
)
abstract class BaakiDatabase : RoomDatabase() {

    abstract fun customerDao(): CustomerDao
    abstract fun dueDao(): DueDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var instance: BaakiDatabase? = null

        fun getInstance(context: Context): BaakiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaakiDatabase::class.java,
                    "baaki.db"
                ).build().also { instance = it }
            }
    }
}
