package com.example.clinica_veterinaria.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.clinica_veterinaria.data.pref.TokenManager
import com.example.clinica_veterinaria.data.repository.*
import com.example.clinica_veterinaria.ui.auth.*
import com.example.clinica_veterinaria.ui.cita.*
import com.example.clinica_veterinaria.ui.cliente.*
import com.example.clinica_veterinaria.ui.factura.*
import com.example.clinica_veterinaria.ui.historial.*
import com.example.clinica_veterinaria.ui.home.*
import com.example.clinica_veterinaria.ui.mascota.*
import com.example.clinica_veterinaria.ui.servicio.*
import com.example.clinica_veterinaria.ui.veterinario.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Clientes : Screen("clientes")
    object ClienteDetail : Screen("clientes/{id}") { fun create(id: Int) = "clientes/$id" }
    object ClienteForm : Screen("clientes/form?id={id}") { fun create(id: Int? = null) = "clientes/form?id=${id ?: ""}" }
    object Mascotas : Screen("mascotas")
    object MascotaDetail : Screen("mascotas/{id}") { fun create(id: Int) = "mascotas/$id" }
    object MascotaForm : Screen("mascotas/form?id={id}") { fun create(id: Int? = null) = "mascotas/form?id=${id ?: ""}" }
    object Veterinarios : Screen("veterinarios")
    object VeterinarioDetail : Screen("veterinarios/{id}") { fun create(id: Int) = "veterinarios/$id" }
    object VeterinarioForm : Screen("veterinarios/form?id={id}") { fun create(id: Int? = null) = "veterinarios/form?id=${id ?: ""}" }
    object Citas : Screen("citas")
    object CitaDetail : Screen("citas/{id}") { fun create(id: Int) = "citas/$id" }
    object CitaForm : Screen("citas/form?id={id}") { fun create(id: Int? = null) = "citas/form?id=${id ?: ""}" }
    object Historial : Screen("historial")
    object HistorialDetail : Screen("historial/{id}") { fun create(id: Int) = "historial/$id" }
    object HistorialForm : Screen("historial/form?id={id}") { fun create(id: Int? = null) = "historial/form?id=${id ?: ""}" }
    object GestionarTipos : Screen("gestionar_tipos")
    object TipoDetail : Screen("gestionar_tipos/{id}") { fun create(id: Int) = "gestionar_tipos/$id" }
    object TipoForm : Screen("gestionar_tipos/form?id={id}") { fun create(id: Int? = null) = "gestionar_tipos/form?id=${id ?: ""}" }
    object Facturas : Screen("facturas")
    object FacturaDetail : Screen("facturas/{id}") { fun create(id: Int) = "facturas/$id" }
    object FacturaForm : Screen("facturas/form?id={id}") { fun create(id: Int? = null) = "facturas/form?id=${id ?: ""}" }
}

@Composable
fun AppNavigation(navController: NavHostController, tokenManager: TokenManager, authViewModel: AuthViewModel) {
    val authState by authViewModel.uiState.collectAsState()
    val isAdmin by tokenManager.isStaff.collectAsState(initial = false)
    val startDest = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDest) {
        composable(Screen.Login.route) {
            LoginScreen(authViewModel) {
                navController.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } }
            }
        }

        composable(Screen.Home.route) {
            val homeVm = remember { HomeViewModel(tokenManager) }
            HomeScreen(homeVm, onNavigate = { navController.navigate(it) }, onLogout = {
                authViewModel.logout()
                navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
            })
        }

        composable(Screen.Clientes.route) {
            val vm = remember { ClienteViewModel(ClienteRepository(), isAdmin) }
            ClienteListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.ClienteDetail.create(it)) },
                onAdd = { navController.navigate(Screen.ClienteForm.create()) })
        }
        composable(Screen.ClienteDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { ClienteViewModel(ClienteRepository(), isAdmin) }
            ClienteDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.ClienteForm.create(it)) })
        }
        composable(Screen.ClienteForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { ClienteViewModel(ClienteRepository(), isAdmin) }
            ClienteFormScreen(vm, id, onBack = { navController.popBackStack() })
        }

        composable(Screen.Mascotas.route) {
            val vm = remember { MascotaViewModel(MascotaRepository(), isAdmin) }
            MascotaListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.MascotaDetail.create(it)) },
                onAdd = { navController.navigate(Screen.MascotaForm.create()) })
        }
        composable(Screen.MascotaDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { MascotaViewModel(MascotaRepository(), isAdmin) }
            MascotaDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.MascotaForm.create(it)) })
        }
        composable(Screen.MascotaForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { MascotaViewModel(MascotaRepository(), isAdmin) }
            MascotaFormScreen(vm, ClienteRepository(), id, onBack = { navController.popBackStack() })
        }

        composable(Screen.Veterinarios.route) {
            val vm = remember { VeterinarioViewModel(VeterinarioRepository(), isAdmin) }
            VeterinarioListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.VeterinarioDetail.create(it)) },
                onAdd = { navController.navigate(Screen.VeterinarioForm.create()) })
        }
        composable(Screen.VeterinarioDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { VeterinarioViewModel(VeterinarioRepository(), isAdmin) }
            VeterinarioDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.VeterinarioForm.create(it)) })
        }
        composable(Screen.VeterinarioForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { VeterinarioViewModel(VeterinarioRepository(), isAdmin) }
            VeterinarioFormScreen(vm, id, onBack = { navController.popBackStack() })
        }

        composable(Screen.Citas.route) {
            val vm = remember { CitaViewModel(CitaRepository(), isAdmin) }
            CitaListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.CitaDetail.create(it)) },
                onAdd = { navController.navigate(Screen.CitaForm.create()) })
        }
        composable(Screen.CitaDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { CitaViewModel(CitaRepository(), isAdmin) }
            CitaDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.CitaForm.create(it)) })
        }
        composable(Screen.CitaForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { CitaViewModel(CitaRepository(), isAdmin) }
            CitaFormScreen(vm, id, onBack = { navController.popBackStack() })
        }

        composable(Screen.Historial.route) {
            val vm = remember { HistorialViewModel(HistorialRepository(), isAdmin) }
            HistorialListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.HistorialDetail.create(it)) },
                onAdd = { navController.navigate(Screen.HistorialForm.create()) })
        }
        composable(Screen.HistorialDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { HistorialViewModel(HistorialRepository(), isAdmin) }
            HistorialDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.HistorialForm.create(it)) })
        }
        composable(Screen.HistorialForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { HistorialViewModel(HistorialRepository(), isAdmin) }
            HistorialFormScreen(vm, id, onBack = { navController.popBackStack() })
        }

        composable(Screen.GestionarTipos.route) {
            val vm = remember { ServicioViewModel(ServicioRepository(), isAdmin) }
            ServicioListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.TipoDetail.create(it)) },
                onAdd = { navController.navigate(Screen.TipoForm.create()) })
        }
        composable(Screen.TipoDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { ServicioViewModel(ServicioRepository(), isAdmin) }
            ServicioDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.TipoForm.create(it)) })
        }
        composable(Screen.TipoForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { ServicioViewModel(ServicioRepository(), isAdmin) }
            ServicioFormScreen(vm, id, onBack = { navController.popBackStack() })
        }

        composable(Screen.Facturas.route) {
            val vm = remember { FacturaViewModel(FacturaRepository(), isAdmin) }
            FacturaListScreen(vm, isAdmin, onBack = { navController.popBackStack() },
                onItemClick = { navController.navigate(Screen.FacturaDetail.create(it)) })
        }
        composable(Screen.FacturaDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) { back ->
            val vm = remember { FacturaViewModel(FacturaRepository(), isAdmin) }
            FacturaDetailScreen(vm, back.arguments?.getInt("id") ?: 0, isAdmin,
                onBack = { navController.popBackStack() }, onEdit = { navController.navigate(Screen.FacturaForm.create(it)) })
        }
        composable(Screen.FacturaForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })) { back ->
            val id = back.arguments?.getString("id")?.toIntOrNull()
            val vm = remember { FacturaViewModel(FacturaRepository(), isAdmin) }
            FacturaFormScreen(vm, id, onBack = { navController.popBackStack() })
        }
    }
}
