package com.jimnasio.app.di

import android.content.Context
import com.jimnasio.app.data.repository.AuthRepositoryImpl
import com.jimnasio.app.data.repository.ClasesRepositoryImpl
import com.jimnasio.app.data.repository.PerfilRepositoryImpl
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.ClasesRepository
import com.jimnasio.app.domain.repository.PerfilRepository
import com.jimnasio.app.ui.viewmodel.HomeViewModel
import com.jimnasio.app.ui.viewmodel.LoginViewModel
import com.jimnasio.app.ui.viewmodel.PerfilViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.newCoroutineContext

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindPerfilRepository(impl: PerfilRepositoryImpl): PerfilRepository

    @Binds
    abstract fun bindClasesRepository(impl: ClasesRepositoryImpl): ClasesRepository

    @Provides
    @ApplicationContext
    fun provideContext(context: Context): Context = context

    @Provides
    fun provideAuthRepositoryImpl(context: Context): AuthRepositoryImpl =
        AuthRepositoryImpl(context)

    @Provides
    fun providePerfilRepositoryImpl(
        context: Context,
        authRepository: AuthRepositoryImpl
    ): PerfilRepositoryImpl =
        PerfilRepositoryImpl(context, authRepository)

    @Provides
    fun provideClasesRepositoryImpl(): ClasesRepositoryImpl =
        ClasesRepositoryImpl()
}
