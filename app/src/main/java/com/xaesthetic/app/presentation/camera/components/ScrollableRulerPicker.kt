package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.RulerTick
import com.xaesthetic.app.presentation.design.cameraColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

private val TickWidth = 14.dp
private val RulerHeight = 46.dp
private val MajorTickHeight = 28.dp
private val MinorTickHeight = 14.dp
private val CenterIndicatorWidth = 2.dp
private val CenterIndicatorHeight = 34.dp

@Composable
fun ScrollableRulerPicker(
    ticks: List<RulerTick>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    enabled: Boolean,
    followIndex: Int? = null,
    modifier: Modifier = Modifier,
) {
    if (ticks.isEmpty()) return

    val colors = cameraColors
    val safeSelectedIndex = selectedIndex.coerceIn(0, ticks.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeSelectedIndex)
    val flingBehavior = rememberSnapFlingBehavior(listState)
    var userGestureActive by remember { mutableStateOf(false) }
    var lastReportedIndex by remember { mutableIntStateOf(safeSelectedIndex) }
    val highlightedIndex = if (userGestureActive) safeSelectedIndex else (followIndex ?: safeSelectedIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(RulerHeight),
    ) {
        val sidePadding = (maxWidth - TickWidth) / 2

        LazyRow(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(horizontal = sidePadding),
            userScrollEnabled = enabled,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        userGestureActive = true
                    }
                },
        ) {
            itemsIndexed(ticks) { index, tick ->
                val isCentered = index == highlightedIndex.coerceIn(0, ticks.lastIndex)
                Box(
                    modifier = Modifier
                        .width(TickWidth)
                        .height(RulerHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (tick.isMajor) 2.dp else 1.dp)
                            .height(if (tick.isMajor) MajorTickHeight else MinorTickHeight)
                            .background(
                                when {
                                    !enabled -> Color.White.copy(alpha = 0.24f)
                                    isCentered -> colors.active
                                    else -> Color.White.copy(alpha = if (tick.isMajor) 0.75f else 0.45f)
                                },
                            ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(CenterIndicatorWidth)
                .height(CenterIndicatorHeight)
                .background(Color.White),
        )
    }

    LaunchedEffect(safeSelectedIndex, enabled) {
        if (!userGestureActive && !listState.isScrollInProgress) {
            listState.scrollToItem(safeSelectedIndex)
            lastReportedIndex = safeSelectedIndex
        }
    }

    LaunchedEffect(followIndex, enabled) {
        if (followIndex == null || userGestureActive || !enabled) return@LaunchedEffect
        val target = followIndex.coerceIn(0, ticks.lastIndex)
        if (!listState.isScrollInProgress) {
            listState.scrollToItem(target)
            lastReportedIndex = target
        }
    }

    LaunchedEffect(listState, enabled) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { scrolling ->
                if (!scrolling && enabled && userGestureActive) {
                    userGestureActive = false
                    val centeredIndex = listState.centerItemIndex()
                    if (centeredIndex != lastReportedIndex) {
                        lastReportedIndex = centeredIndex
                        onSelectedIndexChange(centeredIndex)
                    }
                }
            }
    }
}

private fun LazyListState.centerItemIndex(): Int {
    val layoutInfo = layoutInfo
    if (layoutInfo.visibleItemsInfo.isEmpty()) return 0
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
    return layoutInfo.visibleItemsInfo.minByOrNull { item ->
        abs((item.offset + item.size / 2) - viewportCenter)
    }?.index ?: 0
}
