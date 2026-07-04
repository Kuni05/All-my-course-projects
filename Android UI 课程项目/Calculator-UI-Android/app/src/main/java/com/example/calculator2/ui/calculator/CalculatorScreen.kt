package com.example.calculator2.ui.calculator

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator2.ui.theme.Calculator2Theme

private enum class KeyStyle {
    Number,
    Accent,
    Primary,
    Memory
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CalculatorState()) }

    val keypadBackground = Color(0xFFF0F1F5)
    val canvasBackground = Color(0xFFE6E7EB)
    val displayWeight = if (state.historyExpanded) 0.44f else 0.34f
    val keypadWeight = 1f - displayWeight

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground)
    ) {
        CalculatorDisplay(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .weight(displayWeight)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            onToggleHistory = { state = CalculatorEngine.toggleHistory(state) },
            onClearHistory = { state = CalculatorEngine.clearHistory(state) },
            onSelectHistory = { entry -> state = CalculatorEngine.applyHistoryEntry(state, entry) }
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(keypadWeight),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = keypadBackground
        ) {
            Keypad(
                onKeyClick = { key -> state = CalculatorEngine.onKey(state, key) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun CalculatorDisplay(
    state: CalculatorState,
    onToggleHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onSelectHistory: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayFontSize = when {
        state.display.length <= 9 -> 54.sp
        state.display.length <= 12 -> 46.sp
        state.display.length <= 16 -> 40.sp
        else -> 34.sp
    }

    val displayTextStyle = TextStyle(
        lineHeight = displayFontSize,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "::",
                color = Color(0xFF4B4D55),
                fontSize = 22.sp,
                letterSpacing = 3.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onToggleHistory) {
                    Text(text = if (state.historyExpanded) "Hide" else "History")
                }
                TextButton(onClick = onClearHistory, enabled = state.history.isNotEmpty()) {
                    Text(text = "Clear")
                }
            }
        }

        if (state.expressionPreview.isNotBlank()) {
            Text(
                text = state.expressionPreview,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                color = Color(0xFF6B6E75),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 16.sp
            )
        }

        if (state.historyExpanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .heightIn(min = 88.dp, max = 170.dp),
                color = Color(0xFFF8F9FC),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (state.history.isEmpty()) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "No history", color = Color(0xFF7D8088))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.history.asReversed()) { entry ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectHistory(entry) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = entry.expression,
                                    color = Color(0xFF7D8088),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.result,
                                    color = Color(0xFF1F2129),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 2.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = state.display,
                fontSize = displayFontSize,
                style = displayTextStyle,
                textAlign = TextAlign.End,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                color = Color(0xFF1F2129)
            )
            Text(
                text = "|",
                fontSize = displayFontSize,
                style = displayTextStyle,
                color = Color(0xFF2E72FF)
            )
        }
    }
}

@Composable
private fun Keypad(
    onKeyClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 12.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        KeyRow(
            keys = listOf("MC", "M+", "M-", "MR"),
            styles = listOf(KeyStyle.Memory, KeyStyle.Memory, KeyStyle.Memory, KeyStyle.Memory),
            onKeyClick = onKeyClick
        )

        KeyRow(
            keys = listOf("C", "/", "x", "DEL"),
            styles = listOf(KeyStyle.Accent, KeyStyle.Accent, KeyStyle.Accent, KeyStyle.Accent),
            onKeyClick = onKeyClick
        )

        KeyRow(
            keys = listOf("7", "8", "9", "-"),
            styles = listOf(KeyStyle.Number, KeyStyle.Number, KeyStyle.Number, KeyStyle.Accent),
            onKeyClick = onKeyClick
        )

        KeyRow(
            keys = listOf("4", "5", "6", "+"),
            styles = listOf(KeyStyle.Number, KeyStyle.Number, KeyStyle.Number, KeyStyle.Accent),
            onKeyClick = onKeyClick
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Column(
                modifier = Modifier.weight(3f),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalculatorKeyButton(
                        label = "1",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick("1") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CalculatorKeyButton(
                        label = "2",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick("2") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CalculatorKeyButton(
                        label = "3",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick("3") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalculatorKeyButton(
                        label = "%",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick("%") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CalculatorKeyButton(
                        label = "0",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick("0") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CalculatorKeyButton(
                        label = ".",
                        style = KeyStyle.Number,
                        onClick = { onKeyClick(".") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            CalculatorKeyButton(
                label = "=",
                style = KeyStyle.Primary,
                onClick = { onKeyClick("=") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(38.dp)
            )
        }
    }
}

@Composable
private fun ColumnScope.KeyRow(
    keys: List<String>,
    styles: List<KeyStyle>,
    onKeyClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        keys.forEachIndexed { index, key ->
            CalculatorKeyButton(
                label = key,
                style = styles[index],
                onClick = { onKeyClick(key) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .aspectRatio(1f)
            )
        }
    }
}

@Composable
private fun CalculatorKeyButton(
    label: String,
    style: KeyStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "button_scale"
    )

    val containerColor = when (style) {
        KeyStyle.Number -> Color(0xFFF7F7F9)
        KeyStyle.Accent -> Color(0xFFF7F7F9)
        KeyStyle.Primary -> Color(0xFF1D5BE1)
        KeyStyle.Memory -> Color(0xFFF3F4F6)
    }

    val contentColor = when (style) {
        KeyStyle.Number -> Color(0xFF1F2129)
        KeyStyle.Accent -> Color(0xFF1D5BE1)
        KeyStyle.Primary -> Color(0xFFFFFFFF)
        KeyStyle.Memory -> Color(0xFF6B6E75)
    }

    val fontWeight = if (style == KeyStyle.Memory) FontWeight.Normal else FontWeight.Medium

    Button(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = shape,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        )
    ) {
        Text(
            text = label,
            fontSize = if (style == KeyStyle.Memory) 16.sp else 22.sp,
            fontWeight = fontWeight
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    Calculator2Theme {
        CalculatorScreen()
    }
}




