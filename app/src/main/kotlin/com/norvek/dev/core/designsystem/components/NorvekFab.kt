package com.norvek.dev.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow          // ← FIX #1: import correcto
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged

// ─── State ────────────────────────────────────────────────────────────────────

enum class FabSize { EXPANDED, COLLAPSED, HIDDEN }

@Stable
class NorvekFabState {

    var fabSize by mutableStateOf(FabSize.EXPANDED)
        private set

    private var lastIndex  by mutableIntStateOf(0)
    private var lastOffset by mutableIntStateOf(0)

    suspend fun observeScroll(listState: LazyListState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
            .distinctUntilChanged()
            .collect { (index, offset): Pair<Int, Int> ->   // FIX #2: tipo explícito
                fabSize = when {
                    index == 0 && offset < 100                              -> FabSize.EXPANDED
                    index == 0                                              -> FabSize.COLLAPSED
                    index > lastIndex || offset - lastOffset > 18          -> FabSize.HIDDEN
                    index < lastIndex || (lastOffset - offset).toInt() > 18 -> FabSize.COLLAPSED  // FIX #3: cast explícito
                    else                                                    -> fabSize
                }
                lastIndex  = index
                lastOffset = offset
            }
    }
}

@Composable
fun rememberNorvekFabState() = remember { NorvekFabState() }

// ─── Component ────────────────────────────────────────────────────────────────

@Composable
fun NorvekFab(
    state: NorvekFabState,
    icon: ImageVector,
    label: String,
    showInRoute: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
) {
    val haptic            = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed         by interactionSource.collectIsPressedAsState()
    val isVisible          = showInRoute && state.fabSize != FabSize.HIDDEN

    // ── Píldora pura: siempre 50% del alto = radio total ─────────────────────
    // 56dp de alto → cornerRadius fijo en 28dp = círculo/píldora perfecta
    // Solo animamos entre tamaño de píldora larga y píldora corta (círculo)
    val cornerRadius = 28.dp   // píldora pura, sin animar shape

    // ── Colores reactivos ─────────────────────────────────────────────────────
    val containerColor by animateColorAsState(
        targetValue = if (isPressed)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "containerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isPressed)
            MaterialTheme.colorScheme.onPrimary
        else
            MaterialTheme.colorScheme.onPrimaryContainer,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "contentColor"
    )

    // ── Elevación por estado ──────────────────────────────────────────────────
    val tonalElevation by animateDpAsState(
        targetValue = when {
            isPressed                         -> 1.dp
            state.fabSize == FabSize.EXPANDED -> 6.dp
            else                              -> 4.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tonalElevation"
    )

    val shadowElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 10.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "shadowElevation"
    )

    // ── Scale press ──────────────────────────────────────────────────────────
    val fabScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "fabScale"
    )

    // ── Visibilidad global ────────────────────────────────────────────────────
    AnimatedVisibility(
        visible  = isVisible,
        enter    = slideInVertically(
            initialOffsetY = { it + 120 },
            animationSpec  = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness    = Spring.StiffnessMediumLow
            )
        ) + fadeIn(tween(220)),
        exit     = slideOutVertically(
            targetOffsetY = { it + 120 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness    = Spring.StiffnessMedium
            )
        ) + fadeOut(tween(160)),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.TopEnd) {

            // ── Superficie píldora ────────────────────────────────────────────
            Surface(
                onClick           = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
                modifier          = Modifier
                    .scale(fabScale)
                    .defaultMinSize(minHeight = 56.dp)
                    .semantics {
                        role               = Role.Button
                        contentDescription = label
                    },
                shape             = RoundedCornerShape(cornerRadius),
                color             = containerColor,
                tonalElevation    = tonalElevation,
                shadowElevation   = shadowElevation,
                interactionSource = interactionSource,
            ) {
                Row(
                    modifier              = Modifier
                        .height(56.dp)
                        .padding(horizontal = 20.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector        = icon,
                        contentDescription = null,
                        tint               = contentColor,
                        modifier           = Modifier.size(24.dp)
                    )

                    // Label se expande/colapsa horizontalmente
                    AnimatedVisibility(
                        visible = state.fabSize == FabSize.EXPANDED,
                        enter   = expandHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness    = Spring.StiffnessMediumLow
                            ),
                            expandFrom    = Alignment.Start
                        ) + fadeIn(tween(180, delayMillis = 60)),
                        exit    = shrinkHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness    = Spring.StiffnessMedium
                            ),
                            shrinkTowards = Alignment.Start
                        ) + fadeOut(tween(100))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text  = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight    = FontWeight.SemiBold,
                                    letterSpacing = (-0.2).sp
                                ),
                                color    = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // ── Badge ─────────────────────────────────────────────────────────
            if (badgeCount != null && badgeCount > 0) {
                AnimatedContent(
                    targetState  = badgeCount,
                    transitionSpec = {
                        (fadeIn(tween(150)) + slideInVertically { -it })
                            .togetherWith(fadeOut(tween(100)) + slideOutVertically { it })
                            .using(SizeTransform(clip = false))
                    },
                    label = "badge"
                ) { count ->
                    Box(
                        modifier         = Modifier
                            .offset(x = 6.dp, y = (-6).dp)
                            .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text  = if (count > 99) "99+" else count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize   = 10.sp
                            ),
                            color    = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.padding(horizontal = 5.dp)
                        )
                    }
                }
            }
        }
    }
}
