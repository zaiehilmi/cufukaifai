package com.zaie.cufukaifai.core.data.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module
@ComponentScan(
    "com.zaie.cufukaifai.core.data",
    "com.zaie.cufukaifai.core.domain.usecase",
    "com.zaie.cufukaifai.core.domain.util"
)
class CoreModule
