package com.example.chocoline.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chocoline.ChocoLineApplication
import com.example.chocoline.data.repository.ChocoLineRepository

@Composable
fun rememberRepository(): ChocoLineRepository {
    val app = LocalContext.current.applicationContext as ChocoLineApplication
    return app.container.repository
}

@Suppress("UNCHECKED_CAST")
fun <T : ViewModel> viewModelFactory(create: () -> T): ViewModelProvider.Factory {
    return object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
    }
}

@Composable
inline fun <reified T : ViewModel> appViewModel(
    repository: ChocoLineRepository = rememberRepository(),
    crossinline factory: (ChocoLineRepository) -> T,
): T {
    return viewModel(
        factory = viewModelFactory { factory(repository) },
    )
}
