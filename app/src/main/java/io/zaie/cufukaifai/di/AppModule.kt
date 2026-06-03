package io.zaie.cufukaifai.di

import io.zaie.cufukaifai.core.data.di.coreModule
import io.zaie.cufukaifai.feature.auth.LoginViewModel
import io.zaie.cufukaifai.feature.dashboard.DashboardViewModel
import io.zaie.cufukaifai.feature.muatnaikSlip.MuatnaikSlipViewModel
import io.zaie.cufukaifai.feature.pelepasan.PelepasanViewModel
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitViewModel
import io.zaie.cufukaifai.feature.startup.SplashViewModel
import io.zaie.cufukaifai.feature.suaikenal.SuaiKenalViewModel
import io.zaie.cufukaifai.feature.tetapan.admin.UrusTahunViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    includes(coreModule)

    viewModel { SplashViewModel(get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { DashboardViewModel(get()) }
    viewModel { MuatnaikSlipViewModel() }
    viewModel { TambahResitViewModel() }
    viewModel { PelepasanViewModel() }
    viewModel { UrusTahunViewModel(get()) }
    viewModel { SuaiKenalViewModel() }
}
