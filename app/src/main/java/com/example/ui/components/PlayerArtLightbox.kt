package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Monster

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.text.style.TextOverflow

/**
 * Fullscreen player-facing lightbox ("Mostrar aos Jogadores").
 * Strictly hides ALL combat statistics (AC, HP, CR, attacks, saves, traits).
 * Supports pinch-to-zoom (1x-3x), double-tap zoom, pan, toggling the creature's name,
 * and optional Gallery stepping (previous / next / open stat sheet).
 */
@Composable
fun PlayerArtLightbox(
    monster: Monster,
    initialShowName: Boolean,
    onShowNameChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    counterLabel: String? = null,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onOpenSheet: (() -> Unit)? = null
) {
    var scale by remember(monster.id) { mutableFloatStateOf(1f) }
    var offset by remember(monster.id) { mutableStateOf(Offset.Zero) }
    var showName by remember(initialShowName) { mutableStateOf(initialShowName) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (scale * zoomChange).coerceIn(1f, 3f)
        scale = nextScale
        offset = if (nextScale > 1.01f) {
            offset + panChange
        } else {
            Offset.Zero
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070709))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("player_art_lightbox")
        ) {
            // Zoomable artwork / type emblem (zero stats leaked!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(monster.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.2f
                                }
                            }
                        )
                    }
                    .transformable(state = transformState)
            ) {
                CreatureArtView(
                    monster = monster,
                    showTypeCaption = true,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(20.dp))
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            // Top bar: toggle creature name + optional counter + close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showName,
                    onClick = {
                        showName = !showName
                        onShowNameChange(showName)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showName) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text(if (showName) "Ocultar nome" else "Mostrar nome") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xCC1E1E24),
                        labelColor = Color(0xFFF3ECE2),
                        iconColor = Color(0xFFF3ECE2),
                        selectedContainerColor = Color(0xCC2E2B36),
                        selectedLabelColor = Color(0xFFFDF8F0),
                        selectedLeadingIconColor = Color(0xFFFDF8F0)
                    ),
                    modifier = Modifier.testTag("lightbox_toggle_name")
                )

                if (counterLabel != null) {
                    Text(
                        text = counterLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFD9CFC0)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lightbox_close")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar visualização",
                        tint = Color(0xFFF3ECE2)
                    )
                }
            }

            // Bottom subtle caption — creature name ONLY, never CR/AC/HP/type secrets
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                if (showName) {
                    Text(
                        text = monster.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFF7F2EA),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onPrevious != null || onNext != null || onOpenSheet != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onPrevious != null) {
                            IconButton(
                                onClick = onPrevious,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xCC1E1E24))
                                    .testTag("lightbox_prev")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Criatura anterior",
                                    tint = Color(0xFFF3ECE2)
                                )
                            }
                        }
                        if (onOpenSheet != null) {
                            FilledTonalButton(
                                onClick = onOpenSheet,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color(0xCC2E2B36),
                                    contentColor = Color(0xFFFDF8F0)
                                ),
                                modifier = Modifier.testTag("lightbox_open_sheet")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Ver ficha")
                            }
                        }
                        if (onNext != null) {
                            IconButton(
                                onClick = onNext,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xCC1E1E24))
                                    .testTag("lightbox_next")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "Próxima criatura",
                                    tint = Color(0xFFF3ECE2)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
