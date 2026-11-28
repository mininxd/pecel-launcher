package app.lawnchair.ui.preferences.about

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.create

class AboutViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val api: GitHubService = gitHubApiRetrofit.create()

    private val nightlyBuildsRepository = NightlyBuildsRepository(
        applicationContext = application,
        api = api,
    )

    private val _uiState = MutableStateFlow(AboutUiState())
    val uiState = _uiState.asStateFlow()
    val updateState = nightlyBuildsRepository.updateState

    init {
        _uiState.update {
            it.copy(
                versionName = BuildConfig.VERSION_NAME,
                commitHash = BuildConfig.COMMIT_HASH,
                coreTeam = team,
                supportAndPr = supportAndPr,
                topLinks = topLinks,
                bottomLinks = bottomLinks,
            )
        }

        viewModelScope.launch(Dispatchers.Default) {
            val activeContributors = fetchActiveContributors()
            val updatedCoreTeam = _uiState.value.coreTeam.map { member ->
                val status = if (member.githubUsername != null && activeContributors.contains(member.githubUsername.lowercase())) ContributorStatus.Active else ContributorStatus.Idle
                member.copy(status = status)
            }
            _uiState.update { it.copy(coreTeam = updatedCoreTeam) }
        }

        if (BuildConfig.APPLICATION_ID.contains("nightly")) {
            nightlyBuildsRepository.checkForUpdate()
            viewModelScope.launch {
                nightlyBuildsRepository.updateState.collect { state ->
                    _uiState.update { it.copy(updateState = state) }
                }
            }
        }
    }

    fun downloadUpdate() {
        nightlyBuildsRepository.downloadUpdate()
    }

    fun installUpdate(file: File) {
        nightlyBuildsRepository.installUpdate(file)
    }

    private suspend fun fetchActiveContributors(): Set<String> {
        return runCatching {
            nightlyBuildsRepository.api.getRepositoryEvents("mininxd", "pecel-launcher")
                .map { it.actor.login.lowercase() }
                .toSet()
        }.getOrDefault(emptySet())
    }

    companion object {
        private val team = listOf(
            TeamMember(
                name = "mininxd",
                role = Role.Development,
                photoUrl = "https://avatars.githubusercontent.com/u/70429604",
                socialUrl = "https://github.com/mininxd",
                githubUsername = "mininxd",
            ),
        )

        private val topLinks = listOf(
            Link(
                iconResId = R.drawable.ic_github,
                labelResId = R.string.github,
                url = "https://github.com/mininxd/pecel-launcher",
            ),
            Link(
                iconResId = R.drawable.ic_website,
                labelResId = R.string.about_upstream_launcher3,
                url = "https://android.googlesource.com/platform/packages/apps/Launcher3",
            ),
            Link(
                iconResId = R.drawable.ic_website,
                labelResId = R.string.about_upstream_lawnchair,
                url = "https://github.com/LawnchairLauncher/lawnchair",
            ),
        )

        private val bottomLinks = emptyList<Link>()

        private val supportAndPr = emptyList<TeamMember>()
    }
}
