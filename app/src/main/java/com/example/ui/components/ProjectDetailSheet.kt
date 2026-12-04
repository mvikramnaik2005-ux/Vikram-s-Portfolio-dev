package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InteractiveDemoType
import com.example.data.ProjectItem
import com.example.ui.ClinicQueueDemoState
import com.example.ui.ClinicStage
import com.example.ui.WaterJugDemoState
import com.example.ui.theme.LocalPortfolioColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailSheet(
    project: ProjectItem,
    waterJugDemo: WaterJugDemoState,
    clinicQueueDemo: ClinicQueueDemoState,
    onSelectWaterJugPreset: (Int) -> Unit,
    onWaterJugStepForward: () -> Unit,
    onWaterJugStepBack: () -> Unit,
    onWaterJugReset: () -> Unit,
    onEnqueueClinicToken: () -> Unit,
    onAdvanceClinicToken: (String) -> Unit,
    onResetClinicQueue: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val portfolioColors = LocalPortfolioColors.current

    BackHandler { onDismiss() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = project.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = portfolioColors.inkMuted
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_project_detail_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.cd_close_sheet)
                    )
                }
            }

            Text(
                text = project.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Architecture / Engineering Highlights
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = portfolioColors.surfaceElevated,
                border = BorderStroke(1.dp, portfolioColors.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Key Highlights",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    project.highlights.forEach { bullet ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = portfolioColors.cyanAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Optional Interactive Demo
            when (project.interactiveDemoType) {
                InteractiveDemoType.WATER_JUG_BFS -> {
                    WaterJugInteractiveDemo(
                        demoState = waterJugDemo,
                        onSelectPreset = onSelectWaterJugPreset,
                        onStepForward = onWaterJugStepForward,
                        onStepBack = onWaterJugStepBack,
                        onReset = onWaterJugReset
                    )
                }

                InteractiveDemoType.CLINIC_QUEUE_PRD -> {
                    ClinicQueueInteractiveDemo(
                        demoState = clinicQueueDemo,
                        onEnqueue = onEnqueueClinicToken,
                        onAdvanceToken = onAdvanceClinicToken,
                        onReset = onResetClinicQueue
                    )
                }

                InteractiveDemoType.NONE -> Unit
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                project.techTags.forEach { tag ->
                    TechTagPill(text = tag)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenUrl(project.githubUrl) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_github_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Repository", style = MaterialTheme.typography.labelLarge)
                }

                if (project.demoUrl != null) {
                    OutlinedButton(
                        onClick = { onOpenUrl(project.demoUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_live_demo_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Link", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterJugInteractiveDemo(
    demoState: WaterJugDemoState,
    onSelectPreset: (Int) -> Unit,
    onStepForward: () -> Unit,
    onStepBack: () -> Unit,
    onReset: () -> Unit
) {
    val portfolioColors = LocalPortfolioColors.current
    val solution = demoState.solution
    val currentStep = solution.steps[demoState.currentStepIndex]
    val presets = listOf("(4L, 3L) -> 2L", "(5L, 3L) -> 4L", "(7L, 4L) -> 5L")
    val reachedTarget = currentStep.jugA == solution.target || currentStep.jugB == solution.target

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = portfolioColors.terminalBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live BFS State-Space Explorer",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${solution.visitedCount} states explored",
                    style = MaterialTheme.typography.labelSmall,
                    color = portfolioColors.cyanAccent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = demoState.presetIndex == idx,
                        onClick = { onSelectPreset(idx) },
                        label = {
                            Text(text = label, style = MaterialTheme.typography.labelSmall)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("water_jug_preset_$idx"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // Visual Jug Fill Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                JugVisualMeter(
                    label = "Jug A",
                    current = currentStep.jugA,
                    capacity = solution.capacityA,
                    modifier = Modifier.weight(1f)
                )
                JugVisualMeter(
                    label = "Jug B",
                    current = currentStep.jugB,
                    capacity = solution.capacityB,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (reachedTarget) portfolioColors.successContainer else portfolioColors.surfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (reachedTarget) portfolioColors.success else portfolioColors.hairlineBorder
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Step ${demoState.currentStepIndex}/${solution.steps.lastIndex}  ·  State (${currentStep.jugA}, ${currentStep.jugB})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (reachedTarget) portfolioColors.success else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (reachedTarget) "${currentStep.action} — Goal ${solution.target}L reached!" else currentStep.action,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onStepBack,
                    enabled = demoState.currentStepIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("water_jug_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Prev")
                }

                Button(
                    onClick = onStepForward,
                    enabled = demoState.currentStepIndex < solution.steps.lastIndex,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("water_jug_next_button")
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }

                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("water_jug_reset_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Water Jug demo")
                }
            }
        }
    }
}

@Composable
private fun JugVisualMeter(
    label: String,
    current: Int,
    capacity: Int,
    modifier: Modifier = Modifier
) {
    val portfolioColors = LocalPortfolioColors.current
    val fillRatio by animateFloatAsState(
        targetValue = (current.toFloat() / capacity.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "jugFill"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(portfolioColors.surfaceElevated),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fillRatio)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
            )
            Text(
                text = "${current}L / ${capacity}L",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(4.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = portfolioColors.inkMuted
        )
    }
}

@Composable
private fun ClinicQueueInteractiveDemo(
    demoState: ClinicQueueDemoState,
    onEnqueue: () -> Unit,
    onAdvanceToken: (String) -> Unit,
    onReset: () -> Unit
) {
    val portfolioColors = LocalPortfolioColors.current

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = portfolioColors.terminalBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRD Queue State Simulator",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onEnqueue,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clinic_enqueue_button"),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Walk-in")
                    }
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("clinic_reset_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset queue")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                demoState.tokens.forEach { token ->
                    val stageColor = when (token.stage) {
                        ClinicStage.WAITING -> portfolioColors.inkMuted
                        ClinicStage.TRIAGE -> portfolioColors.warningAccent
                        ClinicStage.IN_CONSULT -> MaterialTheme.colorScheme.primary
                        ClinicStage.COMPLETED -> portfolioColors.success
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = portfolioColors.surfaceElevated,
                        border = BorderStroke(1.dp, portfolioColors.hairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = token.tokenCode,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = token.priority,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (token.priority == "Urgent") portfolioColors.warningAccent else portfolioColors.inkMuted
                                    )
                                }
                                Text(
                                    text = token.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (token.stage != ClinicStage.COMPLETED) {
                                OutlinedButton(
                                    onClick = { onAdvanceToken(token.tokenCode) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("clinic_advance_${token.tokenCode}"),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    border = BorderStroke(1.dp, stageColor.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = stageColor)
                                ) {
                                    Text(
                                        text = "${token.stage.label} ->",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                Text(
                                    text = token.stage.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = stageColor,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
