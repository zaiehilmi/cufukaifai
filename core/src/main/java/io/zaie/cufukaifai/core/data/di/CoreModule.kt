package io.zaie.cufukaifai.core.data.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module
@ComponentScan(
    "io.zaie.cufukaifai.core.data",
    "io.zaie.cufukaifai.core.domain.usecase",
    "io.zaie.cufukaifai.core.domain.util"
)
class CoreModule
