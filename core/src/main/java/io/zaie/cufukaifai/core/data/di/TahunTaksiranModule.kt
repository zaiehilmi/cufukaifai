package io.zaie.cufukaifai.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.zaie.cufukaifai.core.data.remote.tahunTaksiran.TahunTaksiranRepositoryImpl
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TahunTaksiranModule {

    @Binds
    @Singleton
    abstract fun bindTahunTaksiranRepository(
        impl: TahunTaksiranRepositoryImpl,
    ): TahunTaksiranRepository
}