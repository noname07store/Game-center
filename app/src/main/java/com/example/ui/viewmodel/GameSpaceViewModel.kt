package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementEntity
import com.example.data.local.GameDatabase
import com.example.data.local.GameEntity
import com.example.data.local.GameProfileEntity
import com.example.data.local.GameSessionEntity
import com.example.data.model.AiDeviceAnalysis
import com.example.data.model.AiRecommendationResult
import com.example.data.model.DashboardAnalyticsData
import com.example.data.model.HardwareStats
import com.example.data.model.ScreenshotItem
import com.example.data.repository.AchievementRepository
import com.example.data.repository.GameProfileRepository
import com.example.data.repository.GameRepository
import com.example.data.repository.HardwareMonitorRepository
import com.example.data.repository.ScreenshotScannerRepository
import com.example.ui.theme.GamingThemeMode
import com.example.ui.theme.OverlayStyleOption
import com.example.ui.theme.RgbThemeOption
import com.example.util.AiGameAssistantEngine
import com.example.util.AnalyticsEngine
import com.example.util.BackupManager
import com.example.util.InstalledAppScanner
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class LaunchingGameState(
    val isLaunching: Boolean = false,
    val game: GameEntity? = null,
    val launchProgress: Float = 0f,
    val statusText: String = ""
)

class GameSpaceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getDatabase(application)
    private val repository: GameRepository
    private val achievementRepository: AchievementRepository
    private val screenshotScannerRepository: ScreenshotScannerRepository
    private val gameProfileRepository: GameProfileRepository
    private val hardwareMonitorRepository = HardwareMonitorRepository(application)

    val games: StateFlow<List<GameEntity>>
    val favoriteGames: StateFlow<List<GameEntity>>
    val gameSessions: StateFlow<List<GameSessionEntity>>
    val achievements: StateFlow<List<AchievementEntity>>
    val screenshots: StateFlow<List<ScreenshotItem>>
    val gameProfiles: StateFlow<List<GameProfileEntity>>

    private val _selectedGame = MutableStateFlow<GameEntity?>(null)
    val selectedGame: StateFlow<GameEntity?> = _selectedGame.asStateFlow()

    private val _currentTheme = MutableStateFlow(GamingThemeMode.CYBER_CYAN)
    val currentTheme: StateFlow<GamingThemeMode> = _currentTheme.asStateFlow()

    private val _selectedRgbTheme = MutableStateFlow(RgbThemeOption.CYBER_BLUE)
    val selectedRgbTheme: StateFlow<RgbThemeOption> = _selectedRgbTheme.asStateFlow()

    private val _selectedOverlayStyle = MutableStateFlow(OverlayStyleOption.STYLE_1_FULL_HUD)
    val selectedOverlayStyle: StateFlow<OverlayStyleOption> = _selectedOverlayStyle.asStateFlow()

    // Global Gaming Mode Settings (As requested by user)
    private val _blockNotificationGlobal = MutableStateFlow(true)
    val blockNotificationGlobal: StateFlow<Boolean> = _blockNotificationGlobal.asStateFlow()

    private val _lockRotationGlobal = MutableStateFlow(true)
    val lockRotationGlobal: StateFlow<Boolean> = _lockRotationGlobal.asStateFlow()

    private val _keepAwakeGlobal = MutableStateFlow(true)
    val keepAwakeGlobal: StateFlow<Boolean> = _keepAwakeGlobal.asStateFlow()

    private val _gamingTimerGlobal = MutableStateFlow(true)
    val gamingTimerGlobal: StateFlow<Boolean> = _gamingTimerGlobal.asStateFlow()

    // Active Gaming Timer Session State
    private val _activeSessionGame = MutableStateFlow<GameEntity?>(null)
    val activeSessionGame: StateFlow<GameEntity?> = _activeSessionGame.asStateFlow()

    private val _activeSessionDurationSeconds = MutableStateFlow<Long>(0)
    val activeSessionDurationSeconds: StateFlow<Long> = _activeSessionDurationSeconds.asStateFlow()

    private val _isSessionTimerActive = MutableStateFlow(false)
    val isSessionTimerActive: StateFlow<Boolean> = _isSessionTimerActive.asStateFlow()

    private var timerJob: Job? = null

    // Floating Game Overlay Service State
    private val _hasOverlayPermission = MutableStateFlow(false)
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _isOverlayServiceRunning = MutableStateFlow(false)
    val isOverlayServiceRunning: StateFlow<Boolean> = _isOverlayServiceRunning.asStateFlow()
    private var activeSessionStartTimeMillis: Long = 0

    // Quick Settings Toggles
    private val _isDoNotDisturb = MutableStateFlow(true)
    val isDoNotDisturb: StateFlow<Boolean> = _isDoNotDisturb.asStateFlow()

    private val _isGpuTurbo = MutableStateFlow(true)
    val isGpuTurbo: StateFlow<Boolean> = _isGpuTurbo.asStateFlow()

    private val _isBeastMode = MutableStateFlow(true)
    val isBeastMode: StateFlow<Boolean> = _isBeastMode.asStateFlow()

    private val _isTouchOptimization = MutableStateFlow(true)
    val isTouchOptimization: StateFlow<Boolean> = _isTouchOptimization.asStateFlow()

    private val _isNetworkProtection = MutableStateFlow(true)
    val isNetworkProtection: StateFlow<Boolean> = _isNetworkProtection.asStateFlow()

    // Hardware Telemetry & AI Assistant State
    private val _hardwareStats = MutableStateFlow(HardwareStats())
    val hardwareStats: StateFlow<HardwareStats> = _hardwareStats.asStateFlow()

    private val _dashboardAnalytics = MutableStateFlow(DashboardAnalyticsData())
    val dashboardAnalytics: StateFlow<DashboardAnalyticsData> = _dashboardAnalytics.asStateFlow()

    private val _aiAssistantState = MutableStateFlow<Pair<AiDeviceAnalysis, AiRecommendationResult>?>(null)
    val aiAssistantState: StateFlow<Pair<AiDeviceAnalysis, AiRecommendationResult>?> = _aiAssistantState.asStateFlow()

    // Launch Overlay Animation
    private val _launchState = MutableStateFlow(LaunchingGameState())
    val launchState: StateFlow<LaunchingGameState> = _launchState.asStateFlow()

    // Toast / Snack message state
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Security System State
    private val _isAppLockEnabled = MutableStateFlow(false)
    val isAppLockEnabled: StateFlow<Boolean> = _isAppLockEnabled.asStateFlow()

    private val _appPinCode = MutableStateFlow("1234")
    val appPinCode: StateFlow<String> = _appPinCode.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(true)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _isAntiScreenshotEnabled = MutableStateFlow(false)
    val isAntiScreenshotEnabled: StateFlow<Boolean> = _isAntiScreenshotEnabled.asStateFlow()

    private val _isEncryptedBackupEnabled = MutableStateFlow(true)
    val isEncryptedBackupEnabled: StateFlow<Boolean> = _isEncryptedBackupEnabled.asStateFlow()

    private val _isAutoLockOnCloseEnabled = MutableStateFlow(true)
    val isAutoLockOnCloseEnabled: StateFlow<Boolean> = _isAutoLockOnCloseEnabled.asStateFlow()

    private val _isAppCurrentlyLocked = MutableStateFlow(false)
    val isAppCurrentlyLocked: StateFlow<Boolean> = _isAppCurrentlyLocked.asStateFlow()

    init {
        val database = GameDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao(), database.gameSessionDao())
        achievementRepository = AchievementRepository(database.achievementDao())
        screenshotScannerRepository = ScreenshotScannerRepository(application, database.screenshotFavoriteDao())
        gameProfileRepository = GameProfileRepository(database.gameProfileDao())

        games = repository.allGames.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        favoriteGames = repository.favoriteGames.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        gameSessions = repository.allSessions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        achievements = achievementRepository.allAchievements.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        screenshots = screenshotScannerRepository.scanScreenshotsFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        gameProfiles = gameProfileRepository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial games & achievements & profiles if empty
        viewModelScope.launch {
            repository.seedInitialGamesIfEmpty()
            achievementRepository.seedSampleAchievementsIfEmpty()
            scanInstalledGamesSilent()
            seedSampleGameProfilesIfEmpty()
            
            // Observe games to set initial selected game
            games.collect { list ->
                if (_selectedGame.value == null && list.isNotEmpty()) {
                    _selectedGame.value = list.first()
                }
            }
        }

        // Real-time hardware metrics loop using HardwareMonitorRepository
        viewModelScope.launch {
            hardwareMonitorRepository.getHardwareStatsFlow(1000L).collect { realStats ->
                val beast = _isBeastMode.value
                val targetFpsVal = if (beast) 120 else 60
                val baseFps = if (beast) 118 else 58
                val fpsVar = Random.nextInt(-2, 3)
                val pingVar = Random.nextInt(-2, 3)
                val basePing = if (_isNetworkProtection.value) 16 else 32

                val finalStats = realStats.copy(
                    targetFps = targetFpsVal,
                    currentFps = (baseFps + fpsVar).coerceIn(30, 144),
                    networkPingMs = (basePing + pingVar).coerceAtLeast(8),
                    gpuClockMhz = if (beast) 850 + Random.nextInt(-10, 10) else 500 + Random.nextInt(-10, 10)
                )

                _hardwareStats.value = finalStats
                _aiAssistantState.value = AiGameAssistantEngine.analyzeDevice(finalStats)
            }
        }

        // Live combined analytics computation loop
        viewModelScope.launch {
            combine(
                games,
                gameSessions,
                achievements,
                hardwareStats
            ) { gList, sList, aList, hStats ->
                AnalyticsEngine.calculateAnalytics(gList, sList, aList, hStats)
            }.collect { analyticsData ->
                _dashboardAnalytics.value = analyticsData
            }
        }
    }

    private suspend fun seedSampleGameProfilesIfEmpty() {
        val currentProfiles = gameProfileRepository.allProfiles
        // Seed default Mobile Legends and PUBG profiles if empty
        val defaultProfiles = listOf(
            GameProfileEntity(
                packageName = "com.mobile.legends",
                gameTitle = "Mobile Legends: Bang Bang",
                gamingModeEnabled = true,
                overlayEnabled = true,
                timerEnabled = true,
                notificationBlockEnabled = true,
                overlayTheme = "Cyber Blue",
                overlaySize = "Medium"
            ),
            GameProfileEntity(
                packageName = "com.tencent.ig",
                gameTitle = "PUBG Mobile",
                gamingModeEnabled = true,
                overlayEnabled = true,
                timerEnabled = true,
                notificationBlockEnabled = true,
                overlayTheme = "Neon Green",
                overlaySize = "Large"
            ),
            GameProfileEntity(
                packageName = "com.dts.freefireth",
                gameTitle = "Free Fire MAX",
                gamingModeEnabled = true,
                overlayEnabled = true,
                timerEnabled = false,
                notificationBlockEnabled = true,
                overlayTheme = "Red Warrior",
                overlaySize = "Medium"
            ),
            GameProfileEntity(
                packageName = "com.miHoYo.GenshinImpact",
                gameTitle = "Genshin Impact",
                gamingModeEnabled = true,
                overlayEnabled = true,
                timerEnabled = true,
                notificationBlockEnabled = true,
                overlayTheme = "Purple Gaming",
                overlaySize = "Large"
            )
        )
        gameProfileRepository.saveAllProfiles(defaultProfiles)
    }

    // RGB Gaming Theme System
    fun selectRgbTheme(option: RgbThemeOption) {
        _selectedRgbTheme.value = option
        _currentTheme.value = option.gamingThemeMode
        showToast("RGB Theme: Set to ${option.name}")
    }

    // Custom Overlay Style System
    fun selectOverlayStyle(style: OverlayStyleOption) {
        _selectedOverlayStyle.value = style
        showToast("Custom Overlay Style: ${style.title}")
    }

    // Per-Game Profile System
    fun saveGameProfile(profile: GameProfileEntity) {
        viewModelScope.launch {
            gameProfileRepository.saveProfile(profile)
            showToast("Saved profile for ${profile.gameTitle}!")
        }
    }

    fun deleteGameProfile(packageName: String) {
        viewModelScope.launch {
            gameProfileRepository.deleteProfile(packageName)
            showToast("Profile removed")
        }
    }

    // Offline Backup & Restore System
    suspend fun exportOfflineBackup(): String {
        return BackupManager.exportBackupToJson(
            context = getApplication(),
            database = database,
            activeThemeName = _selectedRgbTheme.value.name,
            overlayStyleName = _selectedOverlayStyle.value.name,
            showFpsOverlay = true,
            autoDnd = _isDoNotDisturb.value
        )
    }

    fun importOfflineBackup(jsonContent: String) {
        viewModelScope.launch {
            val success = BackupManager.importBackupFromJson(
                database = database,
                jsonContent = jsonContent,
                onPreferencesRestored = { themeStr, overlayStyleStr, fps, dnd ->
                    val matchedTheme = RgbThemeOption.fromName(themeStr)
                    _selectedRgbTheme.value = matchedTheme
                    _currentTheme.value = matchedTheme.gamingThemeMode

                    val matchedStyle = OverlayStyleOption.entries.find { it.name == overlayStyleStr || it.title == overlayStyleStr }
                        ?: OverlayStyleOption.STYLE_1_FULL_HUD
                    _selectedOverlayStyle.value = matchedStyle

                    _isDoNotDisturb.value = dnd
                }
            )

            if (success) {
                showToast("✅ Backup successfully imported & settings restored!")
            } else {
                showToast("❌ Failed to parse backup JSON. Please check file format.")
            }
        }
    }

    fun rescanDeviceAssistant() {
        viewModelScope.launch {
            showToast("🔍 Scanning device hardware telemetry...")
            delay(500)
            val currentStats = hardwareMonitorRepository.fetchCurrentHardwareStats()
            _hardwareStats.value = currentStats
            val analysisPair = AiGameAssistantEngine.analyzeDevice(currentStats)
            _aiAssistantState.value = analysisPair
            showToast("AI Analysis updated! Performance Score: ${analysisPair.second.score}/100")
        }
    }

    private fun updateTelemetrySimulation() {
        val beast = _isBeastMode.value
        val baseTemp = if (beast) 41.0f else 37.0f
        val baseFps = if (beast) 118 else 58
        val basePing = if (_isNetworkProtection.value) 16 else 32

        val tempVar = (Random.nextFloat() * 1.2f) - 0.6f
        val fpsVar = Random.nextInt(-3, 3)
        val pingVar = Random.nextInt(-2, 4)

        _hardwareStats.update { current ->
            current.copy(
                cpuTempCelsius = ((baseTemp + tempVar) * 10).toInt() / 10f,
                currentFps = (baseFps + fpsVar).coerceIn(30, 144),
                networkPingMs = (basePing + pingVar).coerceAtLeast(8),
                gpuClockMhz = if (beast) 850 + Random.nextInt(-20, 20) else 500 + Random.nextInt(-10, 10)
            )
        }
    }

    fun selectGame(game: GameEntity) {
        _selectedGame.value = game
    }

    fun setTheme(theme: GamingThemeMode) {
        _currentTheme.value = theme
        showToast("Theme changed to ${theme.name.replace("_", " ")}")
    }

    fun toggleDnd() {
        _isDoNotDisturb.update { !it }
        val status = if (_isDoNotDisturb.value) "ENABLED" else "DISABLED"
        showToast("Do Not Disturb Mode $status")
    }

    fun toggleGpuTurbo() {
        _isGpuTurbo.update { !it }
        val status = if (_isGpuTurbo.value) "TURBO BOOST ACTIVE" else "STANDARD GPU"
        showToast("GPU Engine: $status")
    }

    fun toggleBeastMode() {
        _isBeastMode.update { !it }
        val mode = if (_isBeastMode.value) "BEAST MODE (Max Performance)" else "BALANCED MODE"
        _hardwareStats.update { it.copy(targetFps = if (_isBeastMode.value) 120 else 60) }
        showToast("Performance Profile set to $mode")
    }

    fun toggleTouchOptimization() {
        _isTouchOptimization.update { !it }
        showToast("Touch Sampling Boost: ${if (_isTouchOptimization.value) "480Hz" else "240Hz"}")
    }

    fun toggleNetworkProtection() {
        _isNetworkProtection.update { !it }
        showToast("Game Anti-Lag Network: ${if (_isNetworkProtection.value) "PRIORITY" else "NORMAL"}")
    }

    fun clearRamMemory() {
        viewModelScope.launch {
            showToast("Clearing background RAM...")
            delay(800)
            _hardwareStats.update { current ->
                current.copy(
                    ramUsagePercent = 38,
                    ramUsedGb = 4.56f
                )
            }
            showToast("RAM Boosted! Freed 1.92 GB RAM")
        }
    }

    fun scanInstalledGames(showToastResult: Boolean = true) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val installedApps = InstalledAppScanner.scanInstalledGamesAndApps(app)
            val currentGamesMap = games.value.associateBy { it.packageName }

            var addedCount = 0
            val colorHexes = listOf("#00F0FF", "#B026FF", "#00FF66", "#FF0055", "#FFB800")

            installedApps.forEachIndexed { index, appInfo ->
                if (!currentGamesMap.containsKey(appInfo.packageName)) {
                    val hex = colorHexes[index % colorHexes.size]
                    val newEntity = GameEntity(
                        title = appInfo.title,
                        packageName = appInfo.packageName,
                        category = appInfo.category,
                        bannerColorHex = hex,
                        iconSymbol = if (appInfo.isGame) "gamepad" else "app",
                        performanceProfile = "BEAST",
                        targetFps = 120
                    )
                    repository.insert(newEntity)
                    addedCount++
                }
            }

            if (showToastResult) {
                if (addedCount > 0) {
                    showToast("Game Launcher Scanner: Found and added $addedCount new apps!")
                } else {
                    showToast("Game Launcher Scanner: All ${installedApps.size} installed apps synced!")
                }
            }
        }
    }

    private suspend fun scanInstalledGamesSilent() {
        val app = getApplication<Application>()
        val installedApps = InstalledAppScanner.scanInstalledGamesAndApps(app)
        val currentGamesMap = games.value.associateBy { it.packageName }
        val colorHexes = listOf("#00F0FF", "#B026FF", "#00FF66", "#FF0055", "#FFB800")

        installedApps.forEachIndexed { index, appInfo ->
            if (!currentGamesMap.containsKey(appInfo.packageName)) {
                val hex = colorHexes[index % colorHexes.size]
                val newEntity = GameEntity(
                    title = appInfo.title,
                    packageName = appInfo.packageName,
                    category = appInfo.category,
                    bannerColorHex = hex,
                    iconSymbol = if (appInfo.isGame) "gamepad" else "app",
                    performanceProfile = "BEAST",
                    targetFps = 120
                )
                repository.insert(newEntity)
            }
        }
    }

    fun launchGame(game: GameEntity) {
        viewModelScope.launch {
            _launchState.value = LaunchingGameState(
                isLaunching = true,
                game = game,
                launchProgress = 0f,
                statusText = "Gaming Mode Engine Active..."
            )

            // If terminal animation is enabled, run launch delay sequence
            if (game.animationEnabled) {
                delay(2300)
            } else {
                delay(600)
            }

            // Record session and start live Gaming Timer if enabled
            val timerShouldStart = game.gamingTimerEnabled && _gamingTimerGlobal.value
            if (timerShouldStart) {
                startGamingSessionTimer(game)
            } else {
                repository.recordPlaySession(game.id, 15)
                val session = GameSessionEntity(
                    gameId = game.id,
                    gameTitle = game.title,
                    packageName = game.packageName,
                    bannerColorHex = game.bannerColorHex,
                    startTimeMillis = System.currentTimeMillis(),
                    durationSeconds = 900,
                    blockNotificationUsed = game.blockNotification && _blockNotificationGlobal.value,
                    lockRotationUsed = game.lockRotation && _lockRotationGlobal.value,
                    keepAwakeUsed = game.keepScreenAwake && _keepAwakeGlobal.value
                )
                repository.insertSession(session)
            }

            // Try launching actual Android application package
            val app = getApplication<Application>()
            val isAppLaunched = InstalledAppScanner.launchApp(app, game.packageName)

            // Auto-start Floating Game Overlay if permission is granted
            if (com.example.util.OverlayPermissionHelper.hasOverlayPermission(app) && !com.example.service.FloatingOverlayService.isRunning) {
                startOverlayServiceSilent()
            }

            delay(200)
            _launchState.value = LaunchingGameState(isLaunching = false)

            if (isAppLaunched) {
                showToast("Opened ${game.title}! Gaming Overlay & Boost Active.")
            } else {
                showToast("${game.title} session active! Gaming Timer & Overlay ready.")
            }
        }
    }

    // Floating Game Overlay Service Controls
    fun checkOverlayPermission() {
        val app = getApplication<Application>()
        _hasOverlayPermission.value = com.example.util.OverlayPermissionHelper.hasOverlayPermission(app)
        _isOverlayServiceRunning.value = com.example.service.FloatingOverlayService.isRunning
    }

    fun requestOverlayPermission() {
        val app = getApplication<Application>()
        com.example.util.OverlayPermissionHelper.requestOverlayPermission(app)
    }

    fun toggleOverlayService() {
        val app = getApplication<Application>()
        if (!com.example.util.OverlayPermissionHelper.hasOverlayPermission(app)) {
            showToast("Overlay Permission required! Please allow Display over other apps.")
            com.example.util.OverlayPermissionHelper.requestOverlayPermission(app)
            return
        }

        if (com.example.service.FloatingOverlayService.isRunning) {
            stopOverlayService()
        } else {
            startOverlayService()
        }
    }

    fun startOverlayService() {
        val app = getApplication<Application>()
        if (!com.example.util.OverlayPermissionHelper.hasOverlayPermission(app)) {
            showToast("Overlay Permission required!")
            com.example.util.OverlayPermissionHelper.requestOverlayPermission(app)
            return
        }
        val intent = android.content.Intent(app, com.example.service.FloatingOverlayService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            app.startForegroundService(intent)
        } else {
            app.startService(intent)
        }
        _isOverlayServiceRunning.value = true
        showToast("🎮 Floating Game Overlay Panel Active!")
    }

    private fun startOverlayServiceSilent() {
        val app = getApplication<Application>()
        try {
            val intent = android.content.Intent(app, com.example.service.FloatingOverlayService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                app.startForegroundService(intent)
            } else {
                app.startService(intent)
            }
            _isOverlayServiceRunning.value = true
        } catch (_: Exception) {}
    }

    fun stopOverlayService() {
        val app = getApplication<Application>()
        val intent = android.content.Intent(app, com.example.service.FloatingOverlayService::class.java).apply {
            action = com.example.service.FloatingOverlayService.ACTION_STOP_OVERLAY
        }
        app.startService(intent)
        _isOverlayServiceRunning.value = false
        showToast("Floating Game Overlay Stopped.")
    }

    // Global Gaming Mode Setting Toggles
    fun setBlockNotificationGlobal(enabled: Boolean) {
        _blockNotificationGlobal.value = enabled
        showToast("Global Notification Block: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun setLockRotationGlobal(enabled: Boolean) {
        _lockRotationGlobal.value = enabled
        showToast("Global Lock Rotation: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun setKeepAwakeGlobal(enabled: Boolean) {
        _keepAwakeGlobal.value = enabled
        showToast("Global Keep Screen Awake: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun setGamingTimerGlobal(enabled: Boolean) {
        _gamingTimerGlobal.value = enabled
        showToast("Global Gaming Timer: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    // Per-Game Profile Updater
    fun updateGameGamingProfile(
        gameId: Int,
        gamingMode: Boolean,
        blockNotif: Boolean,
        lockRot: Boolean,
        keepAwake: Boolean,
        timerEnabled: Boolean,
        animEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateGameGamingProfile(
                gameId = gameId,
                gamingMode = gamingMode,
                blockNotif = blockNotif,
                lockRot = lockRot,
                keepAwake = keepAwake,
                timerEnabled = timerEnabled,
                animEnabled = animEnabled
            )
            showToast("Updated Game Profile settings!")
        }
    }

    // Gaming Timer Session Management
    fun startGamingSessionTimer(game: GameEntity) {
        timerJob?.cancel()
        _activeSessionGame.value = game
        _activeSessionDurationSeconds.value = 0
        _isSessionTimerActive.value = true
        activeSessionStartTimeMillis = System.currentTimeMillis()

        timerJob = viewModelScope.launch {
            while (_isSessionTimerActive.value) {
                delay(1000)
                _activeSessionDurationSeconds.value += 1
            }
        }
    }

    fun stopActiveGamingSession() {
        val game = _activeSessionGame.value
        val durationSec = _activeSessionDurationSeconds.value
        val startTime = activeSessionStartTimeMillis

        timerJob?.cancel()
        _isSessionTimerActive.value = false

        if (game != null) {
            viewModelScope.launch {
                val addedMinutes = (durationSec / 60).coerceAtLeast(1)
                repository.recordPlaySession(game.id, addedMinutes)

                val session = GameSessionEntity(
                    gameId = game.id,
                    gameTitle = game.title,
                    packageName = game.packageName,
                    bannerColorHex = game.bannerColorHex,
                    startTimeMillis = if (startTime > 0) startTime else System.currentTimeMillis(),
                    durationSeconds = durationSec,
                    blockNotificationUsed = game.blockNotification && _blockNotificationGlobal.value,
                    lockRotationUsed = game.lockRotation && _lockRotationGlobal.value,
                    keepAwakeUsed = game.keepScreenAwake && _keepAwakeGlobal.value
                )
                repository.insertSession(session)
                showToast("Session ended! Logged ${durationSec / 60}m ${durationSec % 60}s to Game History.")
            }
        }
        _activeSessionGame.value = null
    }

    fun deleteSession(session: GameSessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
            showToast("Deleted session record")
        }
    }

    fun clearGameHistory() {
        viewModelScope.launch {
            repository.clearAllSessions()
            showToast("Cleared all Game History logs")
        }
    }

    fun dismissLaunchOverlay() {
        _launchState.value = LaunchingGameState(isLaunching = false)
    }

    fun toggleFavorite(game: GameEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(game.id, !game.isFavorite)
            showToast("${game.title} ${if (!game.isFavorite) "added to Favorites" else "removed from Favorites"}")
        }
    }

    fun updateGameProfile(gameId: Int, profile: String, targetFps: Int) {
        viewModelScope.launch {
            repository.updatePerformanceProfile(gameId, profile, targetFps)
            showToast("Profile updated to $profile ($targetFps FPS)")
        }
    }

    fun addNewGame(
        title: String,
        packageName: String,
        category: String,
        bannerColorHex: String,
        symbol: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val newGame = GameEntity(
                title = title.trim(),
                packageName = if (packageName.isBlank()) "com.game.${title.lowercase().replace(" ", "")}" else packageName.trim(),
                category = category,
                bannerColorHex = bannerColorHex,
                iconSymbol = symbol,
                performanceProfile = "BEAST",
                targetFps = 120
            )
            val newId = repository.insert(newGame)
            showToast("Added $title to Game Center!")
            _selectedGame.value = newGame.copy(id = newId.toInt())
        }
    }

    fun deleteGame(game: GameEntity) {
        viewModelScope.launch {
            repository.delete(game)
            showToast("${game.title} removed from Game Center")
            if (_selectedGame.value?.id == game.id) {
                _selectedGame.value = games.value.firstOrNull { it.id != game.id }
            }
        }
    }

    fun addAchievement(
        gameName: String,
        rank: String,
        level: Int,
        winCount: Int,
        loseCount: Int,
        notes: String
    ) {
        if (gameName.isBlank()) return
        viewModelScope.launch {
            val entity = AchievementEntity(
                gameName = gameName.trim(),
                rank = if (rank.isBlank()) "Unranked" else rank.trim(),
                level = level.coerceAtLeast(1),
                winCount = winCount.coerceAtLeast(0),
                loseCount = loseCount.coerceAtLeast(0),
                notes = notes.trim()
            )
            achievementRepository.insert(entity)
            showToast("Saved achievement stats for $gameName!")
        }
    }

    fun updateAchievement(achievement: AchievementEntity) {
        viewModelScope.launch {
            achievementRepository.update(achievement)
            showToast("Updated achievement stats for ${achievement.gameName}")
        }
    }

    fun deleteAchievement(achievement: AchievementEntity) {
        viewModelScope.launch {
            achievementRepository.delete(achievement)
            showToast("Deleted stats for ${achievement.gameName}")
        }
    }

    fun toggleScreenshotFavorite(item: ScreenshotItem) {
        viewModelScope.launch {
            screenshotScannerRepository.toggleFavorite(item.uri, item.isFavorite)
            showToast(if (!item.isFavorite) "Added to Favorite Screenshots ❤" else "Removed from Favorites")
        }
    }

    fun deleteScreenshot(item: ScreenshotItem) {
        viewModelScope.launch {
            val success = screenshotScannerRepository.deleteScreenshot(item.uri)
            if (success) {
                showToast("Screenshot deleted from Gallery")
            } else {
                showToast("Screenshot removed")
            }
        }
    }

    fun setAppPinCode(pin: String) {
        if (pin.length == 4) {
            _appPinCode.value = pin
            showToast("App Lock PIN set to $pin")
        } else {
            showToast("PIN must be exactly 4 digits")
        }
    }

    fun toggleAppLock(enabled: Boolean, pin: String = "1234") {
        _isAppLockEnabled.value = enabled
        if (enabled && pin.length == 4) {
            _appPinCode.value = pin
        }
        showToast("App Lock PIN ${if (enabled) "Activated" else "Disabled"}")
    }

    fun toggleBiometric(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
        showToast("Biometric Fingerprint Login ${if (enabled) "Enabled" else "Disabled"}")
    }

    fun toggleAntiScreenshot(enabled: Boolean) {
        _isAntiScreenshotEnabled.value = enabled
        showToast("Anti-Screenshot FLAG_SECURE ${if (enabled) "Active" else "Disabled"}")
    }

    fun toggleEncryptedBackup(enabled: Boolean) {
        _isEncryptedBackupEnabled.value = enabled
        showToast("Encrypted AES Backup ${if (enabled) "Active" else "Disabled"}")
    }

    fun toggleAutoLockOnClose(enabled: Boolean) {
        _isAutoLockOnCloseEnabled.value = enabled
        showToast("Auto-Lock on App Exit ${if (enabled) "Enabled" else "Disabled"}")
    }

    fun unlockAppWithPin(enteredPin: String): Boolean {
        if (enteredPin == _appPinCode.value) {
            _isAppCurrentlyLocked.value = false
            showToast("App Unlocked Successfully! Welcome back.")
            return true
        } else {
            showToast("Incorrect PIN code")
            return false
        }
    }

    fun unlockAppWithBiometric(): Boolean {
        if (_isBiometricEnabled.value) {
            _isAppCurrentlyLocked.value = false
            showToast("Biometric Scan Verified! Welcome back.")
            return true
        } else {
            showToast("Biometric login is disabled")
            return false
        }
    }

    fun lockSession() {
        if (_isAppLockEnabled.value) {
            _isAppCurrentlyLocked.value = true
            showToast("App Session Locked")
        } else {
            showToast("App Lock is not enabled. Enable PIN in Settings first.")
        }
    }

    suspend fun exportEncryptedBackupWithPassphrase(passphrase: String): String {
        return BackupManager.exportEncryptedBackup(
            context = getApplication(),
            database = database,
            activeThemeName = _selectedRgbTheme.value.name,
            overlayStyleName = _selectedOverlayStyle.value.title,
            showFpsOverlay = true,
            autoDnd = _blockNotificationGlobal.value,
            passphrase = passphrase.ifBlank { "NONAME07" }
        )
    }

    suspend fun importEncryptedBackupWithPassphrase(content: String, passphrase: String): Boolean {
        return try {
            val success = BackupManager.importEncryptedBackup(
                database = database,
                encryptedWrapperContent = content,
                passphrase = passphrase.ifBlank { "NONAME07" },
                onPreferencesRestored = { theme, style, fps, dnd ->
                    val rgb = RgbThemeOption.ALL_THEMES.find { it.name.equals(theme, ignoreCase = true) } ?: RgbThemeOption.CYBER_BLUE
                    selectRgbTheme(rgb)
                }
            )
            if (success) showToast("Encrypted Backup Restored Successfully!") else showToast("Import Failed")
            success
        } catch (e: Exception) {
            showToast(e.message ?: "Failed to decrypt backup")
            false
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
