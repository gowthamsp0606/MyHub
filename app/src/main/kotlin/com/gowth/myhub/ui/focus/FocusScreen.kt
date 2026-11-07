package com.gowth.myhub.ui.focus

import android.os.CountDownTimer
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gowth.myhub.data.repository.LifeHubRepository
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.ProgressRing
import com.gowth.myhub.ui.components.SectionCard
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.gowth.myhub.music.AmbientSoundManager
import com.gowth.myhub.music.Soundscape
import com.gowth.myhub.ui.components.PillChip
import com.gowth.myhub.ui.components.TonalIconButton
import kotlinx.coroutines.launch

@Composable
fun FocusScreen(
    lifeHubRepository: LifeHubRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedDurationMinutes by remember { mutableStateOf(25) }
    var totalDurationMs by remember { mutableLongStateOf(25 * 60 * 1000L) }
    var timeLeftMs by remember { mutableLongStateOf(25 * 60 * 1000L) }
    var isRunning by remember { mutableStateOf(false) }
    var selectedTag by remember { mutableStateOf("Deep Work") }
    var isAmbientSoundOn by remember { mutableStateOf(AmbientSoundManager.isPlaying) }

    var timer: CountDownTimer? by remember { mutableStateOf(null) }

    fun stopTimer() {
        timer?.cancel()
        timer = null
        isRunning = false
    }

    fun startTimer() {
        stopTimer()
        isRunning = true
        if (isAmbientSoundOn && !AmbientSoundManager.isPlaying) {
            AmbientSoundManager.play()
        }
        timer = object : CountDownTimer(timeLeftMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftMs = millisUntilFinished
            }

            override fun onFinish() {
                isRunning = false
                timeLeftMs = totalDurationMs
                scope.launch {
                    lifeHubRepository.recordFocusSession(selectedDurationMinutes, selectedTag)
                    Toast.makeText(context, "Focus complete! Logged $selectedDurationMinutes mins of $selectedTag.", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    DisposableEffect(Unit) {
        onDispose {
            timer?.cancel()
        }
    }

    val progress = (timeLeftMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
    val minutes = (timeLeftMs / 1000) / 60
    val seconds = (timeLeftMs / 1000) % 60

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "Focus (Pomodoro)",
            subtitle = "Deep Work & Timeboxing",
            navigationIcon = {
                TonalIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onNavigateBack
                )
            },
            actions = {
                AnimatedSunMoonToggle(
                    isDarkTheme = isDarkTheme,
                    onToggle = onToggleTheme
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.size(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProgressRing(
                        progress = progress,
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 14.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedTag,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = {
                            if (isRunning) stopTimer() else startTimer()
                        },
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "Pause" else "Start",
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            stopTimer()
                            timeLeftMs = totalDurationMs
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            }

            item {
                SectionCard(title = "Timer Duration") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 25, 45, 60).forEach { mins ->
                            val isSelected = selectedDurationMinutes == mins
                            Button(
                                onClick = {
                                    selectedDurationMinutes = mins
                                    totalDurationMs = mins * 60 * 1000L
                                    if (!isRunning) {
                                        timeLeftMs = totalDurationMs
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = "${mins}m", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Focus Modes") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Deep Work", "Study", "Coding", "Reading").forEach { tag ->
                            val isSelected = selectedTag == tag
                            Button(
                                onClick = { selectedTag = tag },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = tag, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Offline Ambient Audio") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Ambient Soundscape",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = AmbientSoundManager.currentSoundscape.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = isAmbientSoundOn,
                                onCheckedChange = { checked ->
                                    isAmbientSoundOn = checked
                                    if (checked) {
                                        AmbientSoundManager.play()
                                    } else {
                                        AmbientSoundManager.pause()
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val soundscapes = listOf(
                                Soundscape.RAIN to "🌧️ Rain",
                                Soundscape.BROWN_NOISE to "🎧 Brown",
                                Soundscape.OCEAN_WAVES to "🌊 Ocean",
                                Soundscape.FIREPLACE to "🔥 Campfire",
                                Soundscape.ALPHA_DRONE to "🧘 432Hz"
                            )
                            items(soundscapes) { (soundscape, label) ->
                                PillChip(
                                    selected = AmbientSoundManager.currentSoundscape == soundscape,
                                    onClick = {
                                        AmbientSoundManager.selectSoundscape(soundscape)
                                        if (isAmbientSoundOn) {
                                            AmbientSoundManager.play()
                                        }
                                    },
                                    label = label
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
