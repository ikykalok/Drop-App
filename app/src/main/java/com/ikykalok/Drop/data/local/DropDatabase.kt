package com.ikykalok.Drop.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ikykalok.Drop.data.local.dao.BookmarkDao
import com.ikykalok.Drop.data.local.dao.FavoriteDao
import com.ikykalok.Drop.data.local.dao.HistoryDao
import com.ikykalok.Drop.data.local.entity.BookmarkEntity
import com.ikykalok.Drop.data.local.entity.ConversionHistoryEntity
import com.ikykalok.Drop.data.local.entity.FavoriteEntity

import com.ikykalok.Drop.data.local.dao.PdfAnnotationDao
import com.ikykalok.Drop.data.local.entity.PdfAnnotationEntity

@Database(
    entities = [ConversionHistoryEntity::class, FavoriteEntity::class, BookmarkEntity::class, PdfAnnotationEntity::class],
    version = 8,
    exportSchema = false
)
abstract class DropDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun pdfAnnotationDao(): PdfAnnotationDao
}
