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

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    fun provideAuthRepository(@ApplicationContext context: Context): AuthRepository =
        AuthRepositoryImpl(context)

    @Provides
    fun providePerfilRepository(
        @ApplicationContext context: Context,
        authRepository: AuthRepository
    ): PerfilRepository =
        PerfilRepositoryImpl(context, authRepository)

    @Provides
    fun provideClasesRepository(): ClasesRepository =
        ClasesRepositoryImpl()
}
