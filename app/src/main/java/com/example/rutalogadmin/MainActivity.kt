package com.example.rutalogadmin

import com.example.rutalogadmin.viewmodel.PersonalViewModel
import com.example.rutalogadmin.ui.components.PreferenciaMenu
import androidx.compose.runtime.LaunchedEffect
import com.example.rutalogadmin.ui.theme.PreferenciaTema
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rutalogadmin.ui.navigation.AppNavigation
import com.example.rutalogadmin.ui.theme.RutaLogTheme
import com.example.rutalogadmin.viewmodel.AuthViewModel
import com.example.rutalogadmin.viewmodel.EnvioViewModel
import com.example.rutalogadmin.viewmodel.OperacionViewModel
import com.example.rutalogadmin.viewmodel.PagosViewModel
import com.example.rutalogadmin.viewmodel.RiesgoViewModel
import com.example.rutalogadmin.viewmodel.SyncViewModel

/**
 * RutaLog Perú · App Admin.
 * Toma las dependencias del contenedor (Room, API y repositorios) e inicializa los ViewModel.
 */
class MainActivity : ComponentActivity() {

    /** Al encender la pantalla o volver de otra app, se revisa la red (el sistema la bloquea en segundo plano). */
    override fun onResume() {
        super.onResume()
        (application as RutaLogAdminApplication).contenedor.conectividad.revisarAhora()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La barra superior siempre es azul oscuro: íconos del sistema en blanco.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))

        val contenedor = (application as RutaLogAdminApplication).contenedor

        PreferenciaTema.cargar(this)
        PreferenciaMenu.cargar(this)
        setContent {
            val oscuro = PreferenciaTema.esOscuro()
            LaunchedEffect(oscuro) {
                // La barra superior siempre es azul; la de navegación del sistema sigue el tema elegido.
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                    navigationBarStyle = if (oscuro) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                )
            }
            RutaLogTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.factory(contenedor.authRepository)
                )
                val envioViewModel: EnvioViewModel = viewModel(
                    factory = EnvioViewModel.factory(
                        envioRepository = contenedor.envioRepository,
                        rutaRepository = contenedor.rutaRepository,
                        programarSincronizacion = contenedor::programarSincronizacion
                    )
                )
                val syncViewModel: SyncViewModel = viewModel(
                    factory = SyncViewModel.factory(
                        repositorio = contenedor.syncRepository,
                        conectividad = contenedor.conectividad,
                        simularError = contenedor.simularErrorServidor
                    )
                )
                val operacionViewModel: OperacionViewModel = viewModel(
                    factory = OperacionViewModel.factory(
                        repositorio = contenedor.operacionRepository,
                        envioRepository = contenedor.envioRepository
                    )
                )
                val pagosViewModel: PagosViewModel = viewModel(factory = PagosViewModel.factory(contenedor.pagosRepository))
                val riesgoViewModel: RiesgoViewModel = viewModel(factory = RiesgoViewModel.factory(contenedor.riesgoRepository))
                val personalViewModel: PersonalViewModel = viewModel(factory = PersonalViewModel.factory(contenedor.personalRepository))
                AppNavigation(
                    pagosViewModel = pagosViewModel,
                    riesgoViewModel = riesgoViewModel,
                    personalViewModel = personalViewModel,
                    authViewModel = authViewModel,
                    envioViewModel = envioViewModel,
                    syncViewModel = syncViewModel,
                    operacionViewModel = operacionViewModel
                )
            }
        }
    }
}
