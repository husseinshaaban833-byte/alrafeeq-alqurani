package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ForkRight
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.GitHubRepo
import com.example.ui.QuranViewModel
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

private val GITHUB_PRESETS = listOf(
    "تطبيقات المصحف" to "quran android compose",
    "واجهات API القرآن" to "quran api tafsir",
    "مواقيت الصلاة" to "adhan prayer times kotlin",
    "مشاريع الأذكار" to "hisn muslim adhkar"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GitHubSection(viewModel: QuranViewModel) {
    val context = LocalContext.current
    val state by viewModel.githubState.collectAsStateWithLifecycle()

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var searchInput by remember { mutableStateOf(state.searchQuery) }
    var tokenInput by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (state.publicRepos.isEmpty() && !state.isLoadingRepos) {
            viewModel.searchGitHubRepositories("quran android compose")
        }
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LuxuryHeroGradientCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null, tint = SoftGold, modifier = Modifier.size(28.dp))
                    Text(
                        text = if (state.connectedUser != null) {
                            "متصل بـ GitHub (@${state.connectedUser?.login})"
                        } else {
                            "بوابة GitHub المفتوحة المصدر"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvoryText
                    )
                }
                Text(
                    text = "استكشف المشاريع القرآنية مفتوحة المصدر مباشرة من GitHub، أو اربط حسابك لنسخ مفضلتك وخواطر التدبر احتياطياً إلى GitHub Gist.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSandText
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = ObsidianSurface,
            contentColor = SoftGold
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                modifier = Modifier.testTag("github_explore_tab"),
                text = { Text("مشاريع القرآن") }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                modifier = Modifier.testTag("github_account_tab"),
                text = { Text("حسابي والنسخ الاحتياطي") }
            )
        }

        if (selectedSubTab == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("github_search_input"),
                    singleLine = true,
                    label = { Text("ابحث في مستودعات GitHub") },
                    placeholder = { Text("مثال: quran.com-api أو user:quran") }
                )
                Button(
                    onClick = { viewModel.searchGitHubRepositories(searchInput) },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("github_search_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = DarkGoldText
                    )
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "بحث GitHub")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GITHUB_PRESETS.forEach { (label, query) ->
                    FilterChip(
                        selected = state.searchQuery == query,
                        onClick = {
                            searchInput = query
                            viewModel.searchGitHubRepositories(query)
                        },
                        label = { Text(label) }
                    )
                }
            }

            if (state.isLoadingRepos) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AntiqueGold)
                }
            } else if (!state.reposError.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(state.reposError.orEmpty(), color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = { viewModel.searchGitHubRepositories(searchInput) }) {
                            Text("إعادة المحاولة")
                        }
                    }
                }
            } else if (state.publicRepos.isEmpty()) {
                Text(
                    text = "لم يتم العثور على مستودعات مطابقة. جرّب عبارة بحث أخرى.",
                    color = MutedSandText,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                state.publicRepos.forEach { repo ->
                    GitHubRepoCard(repo = repo, onOpenUrl = openUrl)
                }
            }
        } else {
            // Connected GitHub Account & Private Gist Backup
            val user = state.connectedUser
            if (user == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, tint = SoftGold)
                            Text("ربط حساب GitHub الشخصي", style = MaterialTheme.typography.titleMedium, color = SoftGold)
                        }
                        Text(
                            text = "أدخل رمز الوصول الشخصي (GitHub Personal Access Token) بصلاحية gist أو repo. يُحفظ الرمز محلياً على جهازك فقط.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSandText
                        )
                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("github_token_input"),
                            singleLine = true,
                            label = { Text("GitHub Personal Access Token") },
                            placeholder = { Text("ghp_... أو github_pat_...") },
                            visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showToken = !showToken },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showToken) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showToken) "إخفاء الرمز" else "إظهار الرمز",
                                        tint = SoftGold
                                    )
                                }
                            }
                        )
                        if (!state.accountError.isNullOrBlank()) {
                            Text(state.accountError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.connectGitHubToken(tokenInput) },
                                enabled = !state.isConnectingAccount && tokenInput.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("github_connect_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                            ) {
                                if (state.isConnectingAccount) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkGoldText, strokeWidth = 2.dp)
                                } else {
                                    Text("ربط الحساب", fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = { openUrl("https://github.com/settings/tokens/new?scopes=gist,read:user") },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("إنشاء رمز")
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.titleLarge, color = WarmIvoryText)
                                Text("@${user.login}", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                            }
                            IconButton(
                                onClick = { openUrl(user.htmlUrl) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "فتح الملف الشخصي في GitHub", tint = SoftGold)
                            }
                        }
                        if (user.bio.isNotBlank() && user.bio != "null") {
                            Text(user.bio, style = MaterialTheme.typography.bodyMedium, color = MutedSandText)
                        }
                        Text(
                            text = "المستودعات العامة: ${ArabicTextUtils.toArabicDigits(user.publicRepos)} • المتابعون: ${ArabicTextUtils.toArabicDigits(user.followers)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmIvoryText
                        )

                        Button(
                            onClick = { viewModel.backupQuranNotesToGitHubGist(isPublic = false) },
                            enabled = !state.isBackingUpGist,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("github_backup_gist_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                        ) {
                            if (state.isBackingUpGist) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkGoldText, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("نسخ المفضلة والخواطر احتياطياً (Gist خاص)", fontWeight = FontWeight.Bold)
                            }
                        }

                        state.lastCreatedGist?.let { gist ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openUrl(gist.htmlUrl) },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianSurfaceVariant,
                                border = BorderStroke(0.8.dp, AntiqueGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("آخر نسخة احتياطية مرفوعة", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                                        Text(
                                            text = gist.fileNames.joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmIvoryText
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "فتح Gist", tint = SoftGold)
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.disconnectGitHub() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("github_disconnect_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.Filled.LinkOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text("فصل حساب GitHub", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (state.userRepos.isNotEmpty()) {
                    Text(
                        text = "مستودعاتك على GitHub (${ArabicTextUtils.toArabicDigits(state.userRepos.size)})",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold
                    )
                    state.userRepos.forEach { repo ->
                        GitHubRepoCard(repo = repo, onOpenUrl = openUrl)
                    }
                }

                if (state.userGists.isNotEmpty()) {
                    Text(
                        text = "نسخ Gists المحفوظة",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold
                    )
                    state.userGists.forEach { gist ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openUrl(gist.htmlUrl) },
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(0.8.dp, BorderHairline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = gist.description.ifBlank { gist.fileNames.firstOrNull() ?: "Gist" },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmIvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${if (gist.isPublic) "عام" else "خاص"} • ${gist.createdAt} • ${gist.fileNames.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSandText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "فتح Gist", tint = SoftGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubRepoCard(
    repo: GitHubRepo,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenUrl(repo.htmlUrl) },
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(0.8.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (repo.isPrivate) Icons.Filled.Lock else Icons.Filled.Public,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = repo.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "فتح المستودع في GitHub",
                    tint = MutedSandText,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (repo.description.isNotBlank()) {
                Text(
                    text = repo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmIvoryText.copy(alpha = 0.88f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Text(repo.stars.toString(), style = MaterialTheme.typography.labelMedium, color = WarmIvoryText)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.ForkRight, contentDescription = null, tint = MutedSandText, modifier = Modifier.size(16.dp))
                    Text(repo.forks.toString(), style = MaterialTheme.typography.labelMedium, color = MutedSandText)
                }
                if (repo.language.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianSurfaceVariant
                    ) {
                        Text(
                            text = repo.language,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (repo.licenseName.isNotBlank()) {
                    Text(repo.licenseName, style = MaterialTheme.typography.labelSmall, color = MutedSandText)
                }
            }
        }
    }
}
