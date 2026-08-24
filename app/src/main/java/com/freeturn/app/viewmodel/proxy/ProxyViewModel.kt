package com.freeturn.app.viewmodel.proxy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freeturn.app.data.AppPreferences
import com.freeturn.app.domain.proxy.LogEntry
import com.freeturn.app.domain.proxy.ProxyEngine
import com.freeturn.app.domain.proxy.ProxyPhase
import com.freeturn.app.domain.proxy.ProxyServiceLauncher
import com.freeturn.app.domain.proxy.ProxyStatus
import com.freeturn.app.domain.proxy.ProxyStore
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProxyViewModel(
    private val launcher: ProxyServiceLauncher,
    private val prefs: AppPreferences,
    private val engine: ProxyEngine
) : ViewModel() {

    val status: StateFlow<ProxyStatus> = ProxyStore.status
    val logs: StateFlow<List<LogEntry>> = ProxyStore.logs

    fun start() = launcher.start()

    fun stop() = launcher.stop()

    /** Окно видно - только на это время ядро опрашивают на метрики. */
    fun setMetricsVisible(visible: Boolean) = engine.setMetricsEnabled(visible)

    /**
     * Запуск по открытию окна запрещён: открытие приложения не должно разрывать другой
     * VPN и не должно поднимать наш туннель без явного решения пользователя.
     *
     * Любой старт возможен только по вызову [start] из пользовательского действия.
     */
    fun onForeground(vpnConsent: Boolean) {
        // Intentionally no-op: opening the app must not force disconnect another VPN.
    }

    /** Окно закрыл пользователь; ядро ждёт решения дальше и выдаст новую капчу. */
    fun dismissCaptcha() = ProxyStore.setCaptcha("")

    /** С экрана чистим и файл: сохранять историю против воли пользователя незачем. */
    fun clearLogs() = ProxyStore.clearLogFile()

    /** false - отправлять нечего. */
    fun exportLogs(target: java.io.File): Boolean = ProxyStore.exportLogFile(target)
}
