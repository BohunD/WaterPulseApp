package com.hydroguru.app.data

import android.content.Context
import android.content.res.Resources
import com.hydroguru.app.data.resources.AppResources
import com.hydroguru.app.data.resources.AppResourcesImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier

@Module
@InstallIn(SingletonComponent::class)
object ResourcesModule {
    @ApplicationResources
    @Provides
    fun providesApplicationResources(@ApplicationContext context: Context): Resources = context.resources

    @ApplicationResources
    @Provides
    fun providesResources(@ApplicationContext context: Context): AppResources = AppResourcesImpl(context.resources)
}

@Retention(AnnotationRetention.BINARY)
@Qualifier
annotation class ApplicationResources