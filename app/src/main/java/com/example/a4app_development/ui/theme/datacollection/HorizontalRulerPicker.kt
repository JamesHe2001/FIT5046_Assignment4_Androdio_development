package com.example.a4app_development.ui.theme.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun HorizontalRulerPicker(
    value: Int,
    valueRange: IntRange,
    unitLabel: String,
    onValueChange: (Int) -> Unit
) {

    val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = value - valueRange.first)

    val flingBehavior = rememberSnapFlingBehavior(lazyListState)


    val itemWidthDp = 16.dp

    val itemWidthPx = LocalDensity.current.run { itemWidthDp.toPx() }


    LaunchedEffect(
        key1 = lazyListState.firstVisibleItemIndex,
        key2 = lazyListState.firstVisibleItemScrollOffset
    ) {
        val centerIndex = findCenterIndex(lazyListState, itemWidthPx)

        val newValue = (valueRange.first + centerIndex).coerceIn(valueRange)
        onValueChange(newValue)
    }


    Text(
        text = "$value $unitLabel",
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)//Height of ruler
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF222222))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {

        LazyRow(
            state = lazyListState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(horizontal = 179.5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            items(valueRange.count()) { idx ->
                val actualValue = valueRange.first + idx

                RulerMarkItem(actualValue)
            }
        }


        Box(
            modifier = Modifier
                .height(60.dp)
                .width(2.dp)
                .background(Color(0xFFFF6D00))
        )
    }
}


@Composable
fun RulerMarkItem(value: Int) {
    val isLongMark = (value % 10 == 0)
    val lineHeight = if (isLongMark) 40.dp else 20.dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(20.dp) //  itemWidthDp
    ) {

        Box(
            modifier = Modifier
                .width(2.dp)
                .height(lineHeight)
                .background(Color.Gray)
        )

        if (isLongMark) {
            Text(
                text = "$value",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}


fun findCenterIndex(state: LazyListState, itemWidthPx: Float): Int {
    val firstIndex = state.firstVisibleItemIndex
    val firstOffsetPx = state.firstVisibleItemScrollOffset.toFloat()

    val offsetItems = firstOffsetPx / itemWidthPx

    val exactIndex = firstIndex + offsetItems

    return exactIndex.roundToInt()
}
