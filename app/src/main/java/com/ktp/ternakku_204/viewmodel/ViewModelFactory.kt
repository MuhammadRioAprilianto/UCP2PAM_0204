package com.ktp.ternakku_204.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ktp.ternakku_204.TernakApp
import kotlin.reflect.KClass

fun CreationExtras.ternakApp(): TernakApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApp

object ViewModelFactory : ViewModelProvider.Factory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            LoginViewModel(ternakApp().container.authRepository)
        }
        initializer {
            RegisterViewModel(ternakApp().container.authRepository)
        }
        initializer {
            val container = ternakApp().container
            HewanListViewModel(
                hewanRepo = container.hewanRepository,
                authRepo = container.authRepository
            )
        }
    }

    fun provideHewanFormFactory(id: Int?): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = ternakApp().container
            HewanFormViewModel(container.hewanRepository, id)
        }
    }

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return Factory.create(modelClass, extras)
    }

    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        return Factory.create(modelClass, extras)
    }
}
