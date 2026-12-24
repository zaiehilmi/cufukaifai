package com.zaie.cufukaifai.di

import com.zaie.cufukaifai.core.data.di.CoreModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module(includes = [CoreModule::class])
@ComponentScan("com.zaie.cufukaifai")
@Configuration
class AppModule
