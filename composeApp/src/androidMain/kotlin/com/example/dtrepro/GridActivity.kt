package com.example.dtrepro

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * H-DEV landing-point repro: dense grid of small clickable cells with gaps, so a
 * DOWN in a gap is inside the 48dp minimum-touch-target of several cells (near
 * candidates, hasHit=false) while a DOWN at a cell center is one direct hit.
 */
class GridActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MainThreadWatchdog.start()
        Log.i("DTREPRO", "home_ready")
        setContent { GridScreen() }
    }
}

private const val ROWS = 20
private const val COLS = 6
private const val DEPTH = 12

@Composable
fun GridScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(ROWS) { r ->
            Row {
                repeat(COLS) { c ->
                    GridCell(r, c)
                }
            }
        }
    }
}

@Composable
private fun GridCell(r: Int, c: Int) {
    var cellModifier: Modifier = Modifier.size(40.dp)
    if (r == 10 && c == 2) {
        cellModifier = cellModifier.onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            Log.i("DTGRID", "cell r=10 c=2 bounds=${b.left},${b.top},${b.right},${b.bottom}")
        }
    }
    Box(
        cellModifier
            .padding(6.dp)
            .clickable { Log.i("DTGRID", "click r=$r c=$c d=0") }
    ) {
        NestedChain(r, c, DEPTH)
    }
}

@Composable
private fun NestedChain(r: Int, c: Int, depth: Int) {
    if (depth == 0) {
        Text(".", fontSize = 8.sp)
        return
    }
    Box(
        Modifier
            .fillMaxSize()
            .clickable { Log.i("DTGRID", "click r=$r c=$c d=$depth") }
    ) {
        NestedChain(r, c, depth - 1)
    }
}
