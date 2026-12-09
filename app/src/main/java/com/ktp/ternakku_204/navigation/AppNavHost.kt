package com.ktp.ternakku_204.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ktp.ternakku_204.repository.AuthRepository
import com.ktp.ternakku_204.view.HewanFormScreen
import com.ktp.ternakku_204.view.HewanListScreen
import com.ktp.ternakku_204.view.LoginScreen
import com.ktp.ternakku_204.view.RegisterScreen
import com.ktp.ternakku_204.viewmodel.HewanFormViewModel
import com.ktp.ternakku_204.viewmodel.HewanListViewModel
import com.ktp.ternakku_204.viewmodel.LoginViewModel
import com.ktp.ternakku_204.viewmodel.RegisterViewModel
import com.ktp.ternakku_204.viewmodel.ViewModelFactory
import kotlinx.coroutines.flow.first

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authRepository) {
        val savedToken = authRepository.token.first()
        startDestination = if (!savedToken.isNullOrBlank()) {
            Routes.HEWAN_LIST
        } else {
            Routes.LOGIN
        }
    }

    val resolvedStart = startDestination
    if (resolvedStart == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = resolvedStart,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) { backStackEntry ->
            val loginViewModel: LoginViewModel = viewModel(factory = ViewModelFactory)
            val email by loginViewModel.email.collectAsState()
            val password by loginViewModel.password.collectAsState()
            val loginState by loginViewModel.loginState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            val loginMessage = backStackEntry.savedStateHandle.get<String>("login_message")
            LaunchedEffect(loginMessage) {
                if (!loginMessage.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(loginMessage)
                    backStackEntry.savedStateHandle.set("login_message", null)
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                LoginScreen(
                    email = email,
                    password = password,
                    loginState = loginState,
                    onEmailChange = loginViewModel::onEmailChange,
                    onPasswordChange = loginViewModel::onPasswordChange,
                    onLoginClick = loginViewModel::onLogin,
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    },
                    onLoginSuccess = {
                        loginViewModel.resetState()
                        navController.navigate(Routes.HEWAN_LIST) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel(factory = ViewModelFactory)
            val username by registerViewModel.username.collectAsState()
            val email by registerViewModel.email.collectAsState()
            val password by registerViewModel.password.collectAsState()
            val usernameError by registerViewModel.usernameError.collectAsState()
            val emailError by registerViewModel.emailError.collectAsState()
            val passwordError by registerViewModel.passwordError.collectAsState()
            val registerState by registerViewModel.registerState.collectAsState()

            RegisterScreen(
                username = username,
                email = email,
                password = password,
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                registerState = registerState,
                onUsernameChange = registerViewModel::onUsernameChange,
                onEmailChange = registerViewModel::onEmailChange,
                onPasswordChange = registerViewModel::onPasswordChange,
                onRegisterClick = registerViewModel::register,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("login_message", message)
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HEWAN_LIST) { backStackEntry ->
            val hewanListViewModel: HewanListViewModel = viewModel(factory = ViewModelFactory)
            val listState by hewanListViewModel.listState.collectAsState()
            val query by hewanListViewModel.query.collectAsState()
            val visibleHewan by hewanListViewModel.visible.collectAsState()

            val refresh = backStackEntry.savedStateHandle.get<Boolean>("refresh") ?: false
            LaunchedEffect(refresh) {
                if (refresh) {
                    hewanListViewModel.load()
                    backStackEntry.savedStateHandle.set("refresh", false)
                }
            }

            HewanListScreen(
                listState = listState,
                query = query,
                visibleHewan = visibleHewan,
                events = hewanListViewModel.events,
                onQueryChange = hewanListViewModel::onQueryChange,
                onLoad = hewanListViewModel::load,
                onAddClick = {
                    navController.navigate(Routes.hewanForm())
                },
                onEditClick = { id ->
                    navController.navigate(Routes.hewanForm(id))
                },
                onDeleteClick = { id ->
                    hewanListViewModel.delete(id)
                },
                onLogoutClick = {
                    hewanListViewModel.logout()
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(
                navArgument(Routes.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val hewanIdArg = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: -1
            val hewanId = if (hewanIdArg == -1) null else hewanIdArg

            val hewanFormViewModel: HewanFormViewModel = viewModel(
                factory = ViewModelFactory.provideHewanFormFactory(hewanId)
            )

            val nama by hewanFormViewModel.nama.collectAsState()
            val jenis by hewanFormViewModel.jenis.collectAsState()
            val harga by hewanFormViewModel.harga.collectAsState()
            val tanggalLahir by hewanFormViewModel.tanggalLahir.collectAsState()
            val status by hewanFormViewModel.status.collectAsState()
            val namaError by hewanFormViewModel.namaError.collectAsState()
            val jenisError by hewanFormViewModel.jenisError.collectAsState()
            val hargaError by hewanFormViewModel.hargaError.collectAsState()
            val tanggalError by hewanFormViewModel.tanggalError.collectAsState()
            val saveState by hewanFormViewModel.saveState.collectAsState()

            HewanFormScreen(
                isEdit = hewanId != null,
                nama = nama,
                jenis = jenis,
                harga = harga,
                tanggalLahir = tanggalLahir,
                status = status,
                namaError = namaError,
                jenisError = jenisError,
                hargaError = hargaError,
                tanggalError = tanggalError,
                saveState = saveState,
                onNamaChange = hewanFormViewModel::onNamaChange,
                onJenisChange = hewanFormViewModel::onJenisChange,
                onHargaChange = hewanFormViewModel::onHargaChange,
                onTanggalLahirChange = hewanFormViewModel::onTanggalLahirChange,
                onStatusChange = hewanFormViewModel::onStatusChange,
                onSaveClick = hewanFormViewModel::save,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh", true)
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text)
    }
}
