package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PwaAssetRepository
import com.example.model.AppTab
import com.example.model.BuildersShowcaseData
import com.example.model.PortalConnectionState
import com.example.model.ProjectCategory
import com.example.model.ProjectShowcase
import com.example.model.PwaAssetBundle
import com.example.model.PwaFileTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SbBuildersUiState(
    val selectedTab: AppTab = AppTab.Portal,
    val targetUrl: String = LIVE_PORTAL_URL,
    val currentUrl: String = LIVE_PORTAL_URL,
    val loadProgress: Int = 0,
    val canGoBack: Boolean = false,
    val connectionState: PortalConnectionState = PortalConnectionState.Loading,
    val errorMessage: String? = null,
    val reloadNonce: Int = 0,
    val selectedCategory: ProjectCategory = ProjectCategory.All,
    val selectedProject: ProjectShowcase? = null,
    val selectedPwaFileTab: PwaFileTab = PwaFileTab.Manifest,
    val pwaBundle: PwaAssetBundle = PwaAssetBundle()
) {
    val filteredProjects: List<ProjectShowcase>
        get() = if (selectedCategory == ProjectCategory.All) {
            BuildersShowcaseData.projects
        } else {
            BuildersShowcaseData.projects.filter { it.category == selectedCategory }
        }

    companion object {
        const val LIVE_PORTAL_URL = "https://sb-builders-team-man-vjdj.bolt.host"
        const val LOCAL_PWA_INDEX_URL = "file:///android_asset/index.html"
        const val LOCAL_PWA_OFFLINE_URL = "file:///android_asset/offline.html"
    }
}

class SbBuildersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PwaAssetRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(SbBuildersUiState())
    val uiState: StateFlow<SbBuildersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val bundle = repository.loadPwaBundle()
            _uiState.update { it.copy(pwaBundle = bundle) }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onWebProgressChanged(progress: Int) {
        _uiState.update { state ->
            val nextConnection = when {
                state.connectionState == PortalConnectionState.OfflineError -> PortalConnectionState.OfflineError
                state.currentUrl.startsWith("file:///android_asset/") -> PortalConnectionState.LocalOfflineShell
                progress < 100 -> PortalConnectionState.Loading
                else -> PortalConnectionState.Live
            }
            state.copy(
                loadProgress = progress.coerceIn(0, 100),
                connectionState = nextConnection
            )
        }
    }

    fun onPageStarted(url: String?) {
        val resolved = url ?: _uiState.value.targetUrl
        val isLocal = resolved.startsWith("file:///android_asset/")
        _uiState.update {
            it.copy(
                currentUrl = resolved,
                errorMessage = null,
                connectionState = if (isLocal) {
                    PortalConnectionState.LocalOfflineShell
                } else {
                    PortalConnectionState.Loading
                }
            )
        }
    }

    fun onPageFinished(url: String?, canGoBack: Boolean) {
        val resolved = url ?: _uiState.value.currentUrl
        _uiState.update { state ->
            val nextState = when {
                state.connectionState == PortalConnectionState.OfflineError -> PortalConnectionState.OfflineError
                resolved.startsWith("file:///android_asset/") -> PortalConnectionState.LocalOfflineShell
                else -> PortalConnectionState.Live
            }
            state.copy(
                currentUrl = resolved,
                canGoBack = canGoBack,
                loadProgress = 100,
                connectionState = nextState
            )
        }
    }

    fun onMainFrameError(description: String?) {
        _uiState.update {
            it.copy(
                connectionState = PortalConnectionState.OfflineError,
                errorMessage = description ?: "Unable to connect to sb-builders-team-man-vjdj.bolt.host",
                loadProgress = 100
            )
        }
    }

    fun updateCanGoBack(canGoBack: Boolean) {
        _uiState.update { it.copy(canGoBack = canGoBack) }
    }

    fun openLivePortalAndReload() {
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Portal,
                targetUrl = SbBuildersUiState.LIVE_PORTAL_URL,
                connectionState = PortalConnectionState.Loading,
                errorMessage = null,
                reloadNonce = it.reloadNonce + 1
            )
        }
    }

    fun reloadCurrentPage() {
        _uiState.update {
            it.copy(
                connectionState = if (it.targetUrl.startsWith("file:///android_asset/")) {
                    PortalConnectionState.LocalOfflineShell
                } else {
                    PortalConnectionState.Loading
                },
                errorMessage = null,
                reloadNonce = it.reloadNonce + 1
            )
        }
    }

    fun previewLocalPwaShell(offlineOnly: Boolean = false) {
        val url = if (offlineOnly) {
            SbBuildersUiState.LOCAL_PWA_OFFLINE_URL
        } else {
            SbBuildersUiState.LOCAL_PWA_INDEX_URL
        }
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Portal,
                targetUrl = url,
                connectionState = PortalConnectionState.LocalOfflineShell,
                errorMessage = null,
                reloadNonce = it.reloadNonce + 1
            )
        }
    }

    fun selectCategory(category: ProjectCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectProject(project: ProjectShowcase?) {
        _uiState.update { it.copy(selectedProject = project) }
    }

    fun selectPwaFileTab(tab: PwaFileTab) {
        _uiState.update { it.copy(selectedPwaFileTab = tab) }
    }
}
