/*
 * Vendored from Kyant0/backdrop v2.0.0 (io.github.kyant0:backdrop)
 * https://github.com/Kyant0/backdrop — Copyright 2025 Kyant0, Apache License 2.0
 *
 * Vendored so the library ships as source with this app (binary AARs compiled
 * against older Compose broke at runtime) and to add a backdrop resolution
 * scale for cheaper effect rendering. KMP expect/actual declarations were
 * merged into this single Android source set. Package renamed accordingly.
 */
package com.example.ui.components.backdrop.internal

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toIntSize

private const val MAX_RECORD_DEPTH = 3
private var activeRecordDepth: Int = 0

// Vendored change: the upstream declaration used an experimental Kotlin context
// parameter (`context(node: DelegatableNode)`), which would require enabling
// -Xcontext-parameters for the whole app module; the node is an explicit
// parameter instead.
internal fun DrawScope.recordLayer(
    node: DelegatableNode,
    layer: GraphicsLayer,
    size: IntSize = this.size.toIntSize(),
    block: DrawScope.() -> Unit
): Boolean {
    if (activeRecordDepth >= MAX_RECORD_DEPTH) return false
    val density = node.requireDensity()
    activeRecordDepth++
    try {
        layer.record(size) {
            val prevDensity = drawContext.density
            drawContext.density = density
            try {
                this.block()
            } finally {
                drawContext.density = prevDensity
            }
        }
        return true
    } finally {
        activeRecordDepth--
    }
}
