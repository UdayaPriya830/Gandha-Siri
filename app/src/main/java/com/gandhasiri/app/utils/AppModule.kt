package com.gandhasiri.app.utils

import android.content.Context
import androidx.room.Room
import com.gandhasiri.app.data.local.GandhaSiriDatabase
import com.gandhasiri.app.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): GandhaSiriDatabase =
        Room.databaseBuilder(ctx, GandhaSiriDatabase::class.java, "gandhasiri_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideTreeDao(db: GandhaSiriDatabase): TreeDao = db.treeDao()
    @Provides fun provideGirthLogDao(db: GandhaSiriDatabase): GirthLogDao = db.girthLogDao()
    @Provides fun provideSecurityEventDao(db: GandhaSiriDatabase): SecurityEventDao = db.securityEventDao()
    @Provides fun provideContactDao(db: GandhaSiriDatabase): EmergencyContactDao = db.emergencyContactDao()
}
