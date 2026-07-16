package com.example.dtrepro.tree

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Two independent levers, to find WHICH cuts Dynatrace's calculateTouchInformation
// (which walks the LAYOUT tree — androidx.compose.ui.layout.LayoutInfo — per touch).
//
//   APPLY_160     = PR #160-style: dedup nested clickables + mergeDescendants.
//                   Reduces SEMANTICS/clickable nodes, NOT layout nodes.
//   APPLY_FLATTEN = collapse each nest's `depth` nested Boxes/Columns into ONE
//                   (same text content). Reduces LAYOUT nodes — the thing
//                   calculateTouchInformation actually traverses.
//
// Test (Dynatrace on, default): both false = baseline (freezes); only FLATTEN =
// layout reduction; only 160 = semantics reduction. Compare calculateTouchInformation.
private const val APPLY_160     = false
private const val APPLY_FLATTEN = false

private const val VISIBLE_ITEMS = 60
private const val VISIBLE_NEST  = 16
private const val HIDDEN_SCREENS = 24
private const val HIDDEN_NEST    = 16

@Composable
fun App() {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                repeat(HIDDEN_SCREENS) { s -> HiddenLayer(s) }
                VisibleList()
            }
        }
    }
}

@Composable
private fun HiddenLayer(s: Int) {
    val m = Modifier.fillMaxSize().alpha(0f)
        .then(if (APPLY_160) Modifier.semantics(mergeDescendants = true) {} else Modifier)
    Box(m) { FullScreenNest(HIDDEN_NEST, s, top = true) }
}

@Composable
private fun FullScreenNest(depth: Int, base: Int, top: Boolean) {
    if (APPLY_FLATTEN) {
        // LAYOUT-node reduction: one Box instead of `depth` nested Boxes.
        Box(Modifier.fillMaxSize().clickable { }) { Text("h$base") }
        return
    }
    val addClickable = if (APPLY_160) top else true
    val m = Modifier.fillMaxSize().then(if (addClickable) Modifier.clickable { } else Modifier)
    Box(m) {
        if (depth <= 0) Text("h$base") else FullScreenNest(depth - 1, base, top = false)
    }
}

@Composable
private fun VisibleList() {
    val data = remember { (1..VISIBLE_ITEMS).toList() }
    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
            println("DTSCROLL " + if (scrolling) "scrolling" else "idle")
        }
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(data, key = { it }) { i ->
            val cardMod = Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .heightIn(min = 130.dp)
                .then(if (APPLY_160) Modifier.semantics(mergeDescendants = true) {} else Modifier)
            Card(cardMod) {
                RichNest(VISIBLE_NEST, i, top = true)
            }
        }
    }
}

@Composable
private fun RichNest(depth: Int, base: Int, top: Boolean) {
    if (APPLY_FLATTEN) {
        // LAYOUT-node reduction: ONE flat Column instead of `depth` nested Columns.
        // Identical text content — the layout tree calculateTouchInformation walks
        // per touch shrinks from ~depth nodes to ~1. This is the real lever.
        Column(Modifier.padding(1.dp).clickable { }) {
            for (d in depth downTo 1) Text("nivel $d", style = MaterialTheme.typography.labelSmall)
            Text("n$base", style = MaterialTheme.typography.bodySmall)
        }
        return
    }
    if (depth <= 0) {
        Text("n$base", style = MaterialTheme.typography.bodySmall)
    } else {
        val addClickable = if (APPLY_160) top else true
        val m = Modifier.padding(1.dp).then(if (addClickable) Modifier.clickable { } else Modifier)
        Column(m) {
            Text("nivel $depth", style = MaterialTheme.typography.labelSmall)
            RichNest(depth - 1, base, top = false)
        }
    }
}
