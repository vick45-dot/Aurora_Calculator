package com.example.aurora.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aurora.logic.CalculatorViewModel
import com.example.aurora.ui.theme.*

@Composable
fun CalculatorScreen(vm: CalculatorViewModel = viewModel()) {
    var showHistory by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        // Aurora glow backdrop
        Box(
            Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Aurora3.copy(alpha = 0.22f), Color.Transparent),
                        radius = 900f
                    )
                )
                .align(Alignment.TopEnd)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Aurora1.copy(alpha = 0.16f), Color.Transparent),
                        radius = 800f
                    )
                )
                .align(Alignment.TopStart)
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aurora", color = Mist, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { showHistory = !showHistory }) {
                    Icon(Icons.Rounded.History, contentDescription = "History", tint = Mist)
                }
            }

            // Display
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                AnimatedVisibility(visible = showHistory) {
                    HistoryPanel(vm)
                }

                Text(
                    text = if (vm.expression.isEmpty()) "0" else vm.expression,
                    color = Snow,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .animateContentSize()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (vm.preview.isNotEmpty()) (if (vm.isError) vm.preview else "= ${vm.preview}") else "",
                    color = if (vm.isError) Danger else Aurora1,
                    fontSize = 24.sp,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(24.dp))
            }

            // Keypad
            Keypad(vm)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HistoryPanel(vm: CalculatorViewModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(InkRaised.copy(alpha = 0.7f))
            .padding(16.dp)
    ) {
        if (vm.history.isEmpty()) {
            Text("No history yet", color = Mist, fontSize = 14.sp)
        } else {
            LazyColumn(reverseLayout = true) {
                items(vm.history) { (expr, res) ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(expr, color = Mist, fontSize = 14.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text("= $res", color = Snow, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun Keypad(vm: CalculatorViewModel) {
    val gap = 12.dp
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        KeyRow(gap) {
            CalcKey("AC", KeyStyle.Danger, Modifier.weight(1f)) { vm.clear() }
            CalcKey("()", KeyStyle.Function, Modifier.weight(1f)) { vm.onInput("()") }
            CalcKey("%", KeyStyle.Function, Modifier.weight(1f)) { vm.onInput("%") }
            CalcKey("÷", KeyStyle.Operator, Modifier.weight(1f)) { vm.onInput("÷") }
        }
        KeyRow(gap) {
            CalcKey("7", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("7") }
            CalcKey("8", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("8") }
            CalcKey("9", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("9") }
            CalcKey("×", KeyStyle.Operator, Modifier.weight(1f)) { vm.onInput("×") }
        }
        KeyRow(gap) {
            CalcKey("4", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("4") }
            CalcKey("5", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("5") }
            CalcKey("6", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("6") }
            CalcKey("−", KeyStyle.Operator, Modifier.weight(1f)) { vm.onInput("−") }
        }
        KeyRow(gap) {
            CalcKey("1", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("1") }
            CalcKey("2", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("2") }
            CalcKey("3", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("3") }
            CalcKey("+", KeyStyle.Operator, Modifier.weight(1f)) { vm.onInput("+") }
        }
        KeyRow(gap) {
            CalcKey("0", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput("0") }
            CalcKey(".", KeyStyle.Digit, Modifier.weight(1f)) { vm.onInput(".") }
            BackspaceKey(Modifier.weight(1f)) { vm.delete() }
            CalcKey("=", KeyStyle.Equals, Modifier.weight(1f)) { vm.equals() }
        }
    }
}

@Composable
private fun KeyRow(gap: androidx.compose.ui.unit.Dp, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        content = content
    )
}

@Composable
private fun BackspaceKey(modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(Glass),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete", tint = Snow)
        }
    }
}
