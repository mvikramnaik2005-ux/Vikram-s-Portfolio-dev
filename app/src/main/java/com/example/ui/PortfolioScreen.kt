package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.PortfolioSection
import com.example.export.ResumePdfExporter
import com.example.ui.components.ContactSection
import com.example.ui.components.EducationSection
import com.example.ui.components.HeroSection
import com.example.ui.components.ProjectDetailSheet
import com.example.ui.components.ProjectsSection
import com.example.ui.components.ResumePreviewSheet
import com.example.ui.components.ResumeSection
import com.example.ui.components.SkillsSection
import com.example.ui.theme.LocalPortfolioColors
import kotlinx.coroutines.launch

@Composable
fun PortfolioScreen(
    viewModel: PortfolioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val portfolioColors = LocalPortfolioColors.current

    val activeSection by remember {
        derivedStateOf {
            val firstVisible = listState.firstVisibleItemIndex
            PortfolioSection.entries.lastOrNull { it.itemIndex <= firstVisible }
                ?: PortfolioSection.OVERVIEW
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PortfolioEffect.LaunchEmailClient -> {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(effect.recipient))
                        putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                        putExtra(Intent.EXTRA_TEXT, effect.body)
                    }
                    try {
                        context.startActivity(Intent.createChooser(intent, "Send Email"))
                    } catch (_: Exception) {
                        snackbarHostState.showSnackbar("Validated! Email app unavailable on this device.")
                    }
                }

                is PortfolioEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    fun scrollToSection(section: PortfolioSection) {
        coroutineScope.launch {
            listState.animateScrollToItem(section.itemIndex)
        }
    }

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            viewModel.notifyMessage("Unable to open link: $url")
        }
    }

    fun copyToClipboard(label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        viewModel.notifyMessage("$label copied to clipboard")
    }

    fun exportResumePdf() {
        try {
            ResumePdfExporter.shareResumePdf(context, uiState.resumeData)
        } catch (_: Exception) {
            viewModel.notifyMessage("Could not export PDF on this device.")
        }
    }

    fun printResumePdf() {
        val activity = context as? Activity
        if (activity != null) {
            try {
                ResumePdfExporter.printResume(activity, uiState.resumeData)
            } catch (_: Exception) {
                viewModel.notifyMessage("Print service unavailable on this device.")
            }
        } else {
            exportResumePdf()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = portfolioColors.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            portfolioColors.canvas,
                            MaterialTheme.colorScheme.surface,
                            portfolioColors.canvas
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            val isExpandedScreen = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpandedScreen) {
                    PortfolioNavigationRail(
                        activeSection = activeSection,
                        onSelectSection = ::scrollToSection
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (!isExpandedScreen) {
                        CompactTopNavigationBar(
                            handle = stringResource(id = R.string.portfolio_handle),
                            activeSection = activeSection,
                            onSelectSection = ::scrollToSection
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .widthIn(max = 860.dp)
                                .fillMaxSize()
                                .testTag("portfolio_feed_list"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 48.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(28.dp)
                        ) {
                            item(key = "overview") {
                                HeroSection(
                                    profile = uiState.profile,
                                    onNavigateSection = ::scrollToSection
                                )
                            }

                            item(key = "education") {
                                EducationSection(
                                    education = uiState.education,
                                    expandedCoursework = uiState.selectedCoursework,
                                    onToggleCoursework = viewModel::toggleCoursework
                                )
                            }

                            item(key = "skills") {
                                SkillsSection(
                                    skillGroups = uiState.skillGroups,
                                    isWideLayout = isExpandedScreen
                                )
                            }

                            item(key = "projects") {
                                ProjectsSection(
                                    projects = uiState.filteredProjects,
                                    selectedCategory = uiState.selectedCategory,
                                    onSelectCategory = viewModel::selectProjectCategory,
                                    onInspectProject = viewModel::openProjectDetail,
                                    onOpenUrl = ::openExternalUrl,
                                    isWideLayout = isExpandedScreen
                                )
                            }

                            item(key = "resume") {
                                ResumeSection(
                                    resumeData = uiState.resumeData,
                                    onOpenResumePreview = viewModel::openResumeSheet,
                                    onExportPdf = ::exportResumePdf
                                )
                            }

                            item(key = "contact") {
                                ContactSection(
                                    profile = uiState.profile,
                                    formState = uiState.contactForm,
                                    onCopyText = ::copyToClipboard,
                                    onOpenUrl = ::openExternalUrl,
                                    onOpenDirectEmail = {
                                        openExternalUrl("mailto:${uiState.profile.email}")
                                    },
                                    onNameChange = viewModel::updateContactName,
                                    onEmailChange = viewModel::updateContactEmail,
                                    onSubjectChange = viewModel::updateContactSubject,
                                    onMessageChange = viewModel::updateContactMessage,
                                    onSubmitForm = viewModel::submitContactForm,
                                    isWideLayout = isExpandedScreen
                                )
                            }

                            item(key = "footer") {
                                PortfolioFooter(
                                    name = uiState.profile.fullName,
                                    modifier = Modifier.navigationBarsPadding()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.selectedProjectForDetail?.let { project ->
        ProjectDetailSheet(
            project = project,
            waterJugDemo = uiState.waterJugDemo,
            clinicQueueDemo = uiState.clinicQueueDemo,
            onSelectWaterJugPreset = viewModel::selectWaterJugPreset,
            onWaterJugStepForward = viewModel::stepWaterJugForward,
            onWaterJugStepBack = viewModel::stepWaterJugBack,
            onWaterJugReset = viewModel::resetWaterJug,
            onEnqueueClinicToken = viewModel::enqueueClinicToken,
            onAdvanceClinicToken = viewModel::advanceClinicToken,
            onResetClinicQueue = viewModel::resetClinicQueue,
            onOpenUrl = ::openExternalUrl,
            onDismiss = viewModel::closeProjectDetail
        )
    }

    if (uiState.isResumeSheetOpen) {
        ResumePreviewSheet(
            resumeData = uiState.resumeData,
            onExportPdf = ::exportResumePdf,
            onPrintResume = ::printResumePdf,
            onDismiss = viewModel::closeResumeSheet
        )
    }
}

@Composable
private fun CompactTopNavigationBar(
    handle: String,
    activeSection: PortfolioSection,
    onSelectSection: (PortfolioSection) -> Unit
) {
    val portfolioColors = LocalPortfolioColors.current

    Surface(
        color = portfolioColors.canvas.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, portfolioColors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "VN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = handle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "CSE · AI&ML",
                    style = MaterialTheme.typography.labelSmall,
                    color = portfolioColors.cyanAccent
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortfolioSection.entries.forEach { section ->
                    val isSelected = section == activeSection
                    Surface(
                        onClick = { onSelectSection(section) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("nav_chip_${section.name.lowercase()}"),
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else portfolioColors.hairlineBorder
                        )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else portfolioColors.inkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioNavigationRail(
    activeSection: PortfolioSection,
    onSelectSection: (PortfolioSection) -> Unit
) {
    val portfolioColors = LocalPortfolioColors.current

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "VN",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        PortfolioSection.entries.forEach { section ->
            val selected = section == activeSection
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectSection(section) },
                icon = {
                    Icon(
                        imageVector = sectionIcon(section),
                        contentDescription = section.label
                    )
                },
                label = {
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                modifier = Modifier.testTag("rail_nav_${section.name.lowercase()}"),
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = portfolioColors.inkMuted,
                    unselectedTextColor = portfolioColors.inkMuted
                )
            )
        }
    }
}

@Composable
private fun PortfolioFooter(
    name: String,
    modifier: Modifier = Modifier
) {
    val portfolioColors = LocalPortfolioColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Built with Jetpack Compose · $name",
            style = MaterialTheme.typography.labelSmall,
            color = portfolioColors.inkSubtle
        )
        Text(
            text = "B.Tech CSE (First Year, 2026) · AI&ML & Software Development",
            style = MaterialTheme.typography.labelSmall,
            color = portfolioColors.inkSubtle
        )
    }
}

private fun sectionIcon(section: PortfolioSection): ImageVector = when (section) {
    PortfolioSection.OVERVIEW -> Icons.Outlined.Home
    PortfolioSection.EDUCATION -> Icons.Outlined.School
    PortfolioSection.SKILLS -> Icons.Outlined.Psychology
    PortfolioSection.PROJECTS -> Icons.Outlined.Code
    PortfolioSection.RESUME -> Icons.Outlined.Description
    PortfolioSection.CONTACT -> Icons.Outlined.Email
}
