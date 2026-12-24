package com.vikashsinghapp.scrollingkabrahmastra

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val reasons = listOf("Bore", "Friend ne bheja", "Aadat", "Kaam tha")
private val ink = Color(0xFF202124)
private val accent = Color(0xFFFFCC56)

/** A regular Compose screen. The reason is the label of the selected chip. */
@Composable
fun ScrollOverlay(onClose: () -> Unit, onContinue: (String) -> Unit, modifier: Modifier = Modifier) {
    var choosingReason by rememberSaveable { mutableStateOf(false) }
    val deadline = rememberSaveable { SystemClock.elapsedRealtime() + 5_000L }
    var secondsLeft by remember { mutableIntStateOf(5) }
    LaunchedEffect(deadline) {
        while (true) {
            val remaining = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            secondsLeft = ((remaining + 999L) / 1000L).toInt()
            if (remaining == 0L) break
            delay(minOf(remaining, 250L))
        }
    }
    OverlayContent(
        choosingReason = choosingReason,
        secondsLeft = secondsLeft,
        onClose = onClose,
        onShowReasons = { choosingReason = true },
        onReason = onContinue,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverlayContent(
    choosingReason: Boolean,
    secondsLeft: Int,
    onClose: () -> Unit,
    onShowReasons: () -> Unit,
    onReason: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = Color(0xFFECEAE5)) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFFFFF9EE),
                shadowElevation = 4.dp
            ) {
              Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                PlaceholderImage(Modifier.fillMaxWidth().aspectRatio(1.15f))
                Spacer(Modifier.height(28.dp))
                Text(
                    text = if (choosingReason) "Kyun khol raha hai?" else "Tum beta bas scroll hi karte raho 🤡",
                    color = ink, fontSize = 28.sp, lineHeight = 35.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                if (choosingReason) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        reasons.forEach { reason ->
                            AssistChip(
                                onClick = { onReason(reason) },
                                label = { Text(reason, color = ink) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = Color.White)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ink)
                ) {
                    Text("Band karo", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (!choosingReason) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onShowReasons, enabled = secondsLeft == 0) {
                        Text(if (secondsLeft > 0) "Continue ($secondsLeft)" else "Continue")
                    }
                }
              }
            }
        }
    }
}

@Composable
private fun PlaceholderImage(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = Color(0xFFFFE3AB)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val line = Color(0xFFBE9555)
            drawLine(line, Offset(w * .1f, h * .1f), Offset(w * .9f, h * .9f), strokeWidth = 2.dp.toPx())
            drawLine(line, Offset(w * .9f, h * .1f), Offset(w * .1f, h * .9f), strokeWidth = 2.dp.toPx())
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun ScrollOverlayCountdownPreview() {
    OverlayContent(false, 5, {}, {}, {})
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun ScrollOverlayReasonsPreview() {
    OverlayContent(true, 0, {}, {}, {})
}
