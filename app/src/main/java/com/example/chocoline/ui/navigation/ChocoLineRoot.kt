package com.example.chocoline.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chocoline.ui.catalog.CatalogScreen
import com.example.chocoline.ui.catalog.SaborFormScreen
import com.example.chocoline.ui.costs.CostsScreen
import com.example.chocoline.ui.costs.InsumoFormScreen
import com.example.chocoline.ui.more.MoreScreen
import com.example.chocoline.ui.prepare.PrepareDayScreen
import com.example.chocoline.ui.reports.ReportsScreen
import com.example.chocoline.ui.sales.SalesScreen
import com.example.chocoline.ui.summary.SummaryScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.Vender, "Vender", Icons.Rounded.Icecream),
    Tab(Routes.Resumen, "Resumen", Icons.Rounded.Assessment),
    Tab(Routes.Mas, "Más", Icons.Rounded.MoreHoriz),
)

object Routes {
    const val Vender = "vender"
    const val Resumen = "resumen"
    const val Mas = "mas"
    const val Catalogo = "catalogo"
    const val SaborForm = "sabor/{saborId}"
    const val Preparar = "preparar"
    const val Costos = "costos"
    const val InsumoForm = "insumo/{insumoId}"
    const val Reportes = "reportes"

    fun sabor(id: Long = 0L) = "sabor/$id"
    fun insumo(id: Long = 0L) = "insumo/$id"
}

@Composable
fun ChocoLineRoot() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBottomBar = current in setOf(Routes.Vender, Routes.Resumen, Routes.Mas)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Vender,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.Vender) {
                SalesScreen(onPrepararDia = { navController.navigate(Routes.Preparar) })
            }
            composable(Routes.Resumen) { SummaryScreen() }
            composable(Routes.Mas) {
                MoreScreen(
                    onCatalogo = { navController.navigate(Routes.Catalogo) },
                    onPreparar = { navController.navigate(Routes.Preparar) },
                    onCostos = { navController.navigate(Routes.Costos) },
                    onReportes = { navController.navigate(Routes.Reportes) },
                )
            }
            composable(Routes.Catalogo) {
                CatalogScreen(
                    onBack = { navController.popBackStack() },
                    onNuevo = { navController.navigate(Routes.sabor()) },
                    onEditar = { id -> navController.navigate(Routes.sabor(id)) },
                )
            }
            composable(
                route = Routes.SaborForm,
                arguments = listOf(navArgument("saborId") { type = NavType.LongType }),
            ) { entry ->
                SaborFormScreen(
                    saborId = entry.arguments?.getLong("saborId") ?: 0L,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.Preparar) {
                PrepareDayScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.Costos) {
                CostsScreen(
                    onBack = { navController.popBackStack() },
                    onNuevo = { navController.navigate(Routes.insumo()) },
                )
            }
            composable(
                route = Routes.InsumoForm,
                arguments = listOf(navArgument("insumoId") { type = NavType.LongType }),
            ) { entry ->
                InsumoFormScreen(
                    insumoId = entry.arguments?.getLong("insumoId") ?: 0L,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.Reportes) {
                ReportsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
