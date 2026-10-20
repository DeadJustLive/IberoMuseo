// @pca:start
// @id(data.local.db)
// @kind(service)
// @limit(lines: 70)
// @contract(db: MuseoDatabase(catalogDao, favoriteDao, cartDao, orderDao, getInstance)
// @relates(data.local.entities)
// @relates(data.local.daos)
// @desc(Base de datos Room SQLite local con singleton thread-safe para operacion Offline-First)
// @pca:end
package cl.duoc.iberomuseos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CatalogItemEntity::class,
        SyncMetadataEntity::class,
        FavoriteEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MuseoDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogLocalDao
    abstract fun favoriteDao(): FavoriteLocalDao
    abstract fun cartDao(): CartLocalDao
    abstract fun orderDao(): OrderLocalDao

    companion object {
        @Volatile
        private var instance: MuseoDatabase? = null

        fun getInstance(context: Context): MuseoDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MuseoDatabase::class.java,
                    "ibero_museos_offline.db",
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
