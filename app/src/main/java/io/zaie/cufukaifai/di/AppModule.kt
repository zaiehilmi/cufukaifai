package io.zaie.cufukaifai.di

import io.zaie.cufukaifai.core.data.di.CoreModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module(includes = [CoreModule::class])
@ComponentScan("io.zaie.cufukaifai")
@Configuration
class AppModule
