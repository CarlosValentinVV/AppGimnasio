package com.jimnasio.app.di

import android.content.Context
import com.jimnasio.app.data.repository.AuthRepositoryImpl
import com.jimnasio.app.data.repository.ClasesRepositoryImpl
import com.jimnasio.app.data.repository.PerfilRepositoryImpl
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.ClasesRepository
import com.jimnasio.app.domain.repository.PerfilRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Los repositorios son únicos en toda la app: así el login, la home y el perfil
 * comparten la misma sesión de Supabase en lugar de crear una instancia por pantalla.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideAuthRepository(@ApplicationContext context: Context): AuthRepository =
        AuthRepositoryImpl(context)

    @Provides
    @Singleton
    fun providePerfilRepository(
        @ApplicationContext context: Context,
        authRepository: AuthRepository
    ): PerfilRepository =
        PerfilRepositoryImpl(context, authRepository)

    @Provides
    @Singleton
    fun provideClasesRepository(): ClasesRepository =
        ClasesRepositoryImpl()
}
