package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom horticulture-authentic navigation icons (24x24 viewport) with paired
 * Outlined (unselected) and Filled (selected) variants for every main tab.
 */
object AgriNavIcons {

    private val Ink = SolidColor(Color.Black)

    // -------------------------------------------------------------------------
    // 1. LOCAL PLANTS — Young sapling with two sculpted leaves, apple bud & soil mound
    // -------------------------------------------------------------------------
    val LocalPlantsOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.LocalPlantsOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Soil mound
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 20.2f)
                quadTo(12f, 16.4f, 19.8f, 20.2f)
            }
            // Main stem
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 18.2f)
                lineTo(12f, 7.8f)
            }
            // Tiny apple bud at top
            path(
                stroke = Ink,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.6f)
                curveTo(13.4f, 3.6f, 14.3f, 4.5f, 14.3f, 5.8f)
                curveTo(14.3f, 7.1f, 13.3f, 8.0f, 12f, 8.0f)
                curveTo(10.7f, 8.0f, 9.7f, 7.1f, 9.7f, 5.8f)
                curveTo(9.7f, 4.5f, 10.6f, 3.6f, 12f, 3.6f)
                close()
            }
            // Bud tip stem
            path(
                stroke = Ink,
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                quadTo(12.4f, 2.5f, 13.3f, 2.2f)
            }
            // Left sculpted leaf
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.8f, 15.0f)
                curveTo(8.2f, 15.0f, 5.0f, 13.2f, 4.4f, 9.4f)
                curveTo(8.1f, 9.1f, 10.8f, 11.2f, 11.8f, 15.0f)
                close()
            }
            // Right sculpted leaf
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.2f, 13.2f)
                curveTo(15.8f, 13.2f, 19.0f, 11.4f, 19.6f, 7.6f)
                curveTo(15.9f, 7.3f, 13.2f, 9.4f, 12.2f, 13.2f)
                close()
            }
        }.build()
    }

    val LocalPlantsFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.LocalPlantsFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Filled soil mound
            path(fill = Ink) {
                moveTo(4.0f, 20.6f)
                quadTo(12f, 15.8f, 20.0f, 20.6f)
                close()
            }
            // Main stem
            path(
                stroke = Ink,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 18.5f)
                lineTo(12f, 7.6f)
            }
            // Filled apple bud at top
            path(fill = Ink) {
                moveTo(12f, 3.2f)
                curveTo(13.6f, 3.2f, 14.6f, 4.3f, 14.6f, 5.8f)
                curveTo(14.6f, 7.3f, 13.5f, 8.3f, 12f, 8.3f)
                curveTo(10.5f, 8.3f, 9.4f, 7.3f, 9.4f, 5.8f)
                curveTo(9.4f, 4.3f, 10.4f, 3.2f, 12f, 3.2f)
                close()
            }
            // Bud tip stem
            path(
                stroke = Ink,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.3f)
                quadTo(12.5f, 2.3f, 13.4f, 2.0f)
            }
            // Filled left sculpted leaf
            path(fill = Ink) {
                moveTo(11.6f, 15.2f)
                curveTo(7.9f, 15.2f, 4.5f, 13.4f, 3.9f, 9.2f)
                curveTo(7.9f, 8.8f, 10.7f, 11.1f, 11.6f, 15.2f)
                close()
            }
            // Filled right sculpted leaf
            path(fill = Ink) {
                moveTo(12.4f, 13.4f)
                curveTo(16.1f, 13.4f, 19.5f, 11.6f, 20.1f, 7.4f)
                curveTo(16.1f, 7.0f, 13.3f, 9.3f, 12.4f, 13.4f)
                close()
            }
        }.build()
    }

    // -------------------------------------------------------------------------
    // 2. IMPORTED PLANTS — Minimal globe + import flight arc + sprouting leaf
    // -------------------------------------------------------------------------
    val ImportedPlantsOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.ImportedPlantsOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Globe circle (cx=10.6, cy=13.8, r=6.6)
            path(
                stroke = Ink,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.6f, 7.2f)
                curveTo(14.25f, 7.2f, 17.2f, 10.15f, 17.2f, 13.8f)
                curveTo(17.2f, 17.45f, 14.25f, 20.4f, 10.6f, 20.4f)
                curveTo(6.95f, 20.4f, 4.0f, 17.45f, 4.0f, 13.8f)
                curveTo(4.0f, 10.15f, 6.95f, 7.2f, 10.6f, 7.2f)
                close()
            }
            // Equator line
            path(
                stroke = Ink,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.3f, 13.8f)
                lineTo(16.9f, 13.8f)
            }
            // Meridian ellipse
            path(
                stroke = Ink,
                strokeLineWidth = 1.45f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10.6f, 7.3f)
                curveTo(8.0f, 9.6f, 8.0f, 18.0f, 10.6f, 20.3f)
                moveTo(10.6f, 7.3f)
                curveTo(13.2f, 9.6f, 13.2f, 18.0f, 10.6f, 20.3f)
            }
            // Import / flight arc sweeping over top-left to leaf
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.4f, 9.8f)
                curveTo(5.6f, 4.0f, 11.4f, 2.2f, 16.4f, 4.8f)
            }
            // Small arrowhead hint on flight arc
            path(
                stroke = Ink,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.5f, 2.7f)
                lineTo(16.6f, 4.9f)
                lineTo(13.8f, 5.5f)
            }
            // Sprouting imported leaf at top-right
            path(
                stroke = Ink,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.6f, 9.8f)
                curveTo(16.0f, 6.2f, 18.2f, 4.0f, 21.2f, 3.6f)
                curveTo(21.0f, 7.2f, 18.8f, 9.4f, 15.6f, 9.8f)
                close()
            }
        }.build()
    }

    val ImportedPlantsFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.ImportedPlantsFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Solid globe with crisp negative-space meridian & equator cutouts
            path(
                fill = Ink,
                pathFillType = PathFillType.EvenOdd
            ) {
                // Outer circle (cx=10.6, cy=13.8, r=6.8)
                moveTo(10.6f, 7.0f)
                curveTo(14.36f, 7.0f, 17.4f, 10.04f, 17.4f, 13.8f)
                curveTo(17.4f, 17.56f, 14.36f, 20.6f, 10.6f, 20.6f)
                curveTo(6.84f, 20.6f, 3.8f, 17.56f, 3.8f, 13.8f)
                curveTo(3.8f, 10.04f, 6.84f, 7.0f, 10.6f, 7.0f)
                close()
                // Cutout horizontal equator band
                moveTo(4.7f, 13.15f)
                lineTo(16.5f, 13.15f)
                lineTo(16.5f, 14.45f)
                lineTo(4.7f, 14.45f)
                close()
                // Cutout central vertical meridian ellipse
                moveTo(10.6f, 8.2f)
                curveTo(12.3f, 8.2f, 13.3f, 10.6f, 13.3f, 13.8f)
                curveTo(13.3f, 17.0f, 12.3f, 19.4f, 10.6f, 19.4f)
                curveTo(8.9f, 19.4f, 7.9f, 17.0f, 7.9f, 13.8f)
                curveTo(7.9f, 10.6f, 8.9f, 8.2f, 10.6f, 8.2f)
                close()
            }
            // Bold import / flight arc
            path(
                stroke = Ink,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.2f, 9.8f)
                curveTo(5.4f, 3.9f, 11.4f, 2.0f, 16.3f, 4.6f)
            }
            // Arrowhead on flight arc
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.4f, 2.5f)
                lineTo(16.5f, 4.7f)
                lineTo(13.7f, 5.4f)
            }
            // Solid sprouting leaf at top-right
            path(fill = Ink) {
                moveTo(15.5f, 10.0f)
                curveTo(15.9f, 6.0f, 18.2f, 3.8f, 21.5f, 3.3f)
                curveTo(21.2f, 7.3f, 19.0f, 9.6f, 15.5f, 10.0f)
                close()
            }
        }.build()
    }

    // -------------------------------------------------------------------------
    // 3. ROOTSTOCKS — Grafted stem with V-graft notch, soil line & root tendrils
    // -------------------------------------------------------------------------
    val RootstocksOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.RootstocksOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Soil horizon line
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(3.4f, 13.0f)
                lineTo(20.6f, 13.0f)
            }
            // Rootstock trunk outline with angled graft top
            path(
                stroke = Ink,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.8f, 13.0f)
                lineTo(9.8f, 8.6f)
                lineTo(12.0f, 10.2f)
                lineTo(14.2f, 8.6f)
                lineTo(14.2f, 13.0f)
            }
            // Scion wedge cap poised neatly above V-graft notch
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.8f, 3.2f)
                lineTo(14.2f, 3.2f)
                lineTo(14.2f, 5.9f)
                lineTo(12.0f, 7.6f)
                lineTo(9.8f, 5.9f)
                close()
            }
            // Tiny side bud on scion
            path(
                stroke = Ink,
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(14.4f, 4.4f)
                lineTo(16.6f, 3.3f)
            }
            // Symmetrical branching root tendrils beneath soil
            path(
                stroke = Ink,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Center tap root
                moveTo(12.0f, 13.0f)
                lineTo(12.0f, 21.0f)
                // Left primary lateral root
                moveTo(11.1f, 13.2f)
                quadTo(8.5f, 15.8f, 5.2f, 19.2f)
                // Left secondary root fork
                moveTo(8.8f, 15.8f)
                quadTo(8.2f, 18.2f, 8.3f, 20.6f)
                // Right primary lateral root
                moveTo(12.9f, 13.2f)
                quadTo(15.5f, 15.8f, 18.8f, 19.2f)
                // Right secondary root fork
                moveTo(15.2f, 15.8f)
                quadTo(15.8f, 18.2f, 15.7f, 20.6f)
            }
        }.build()
    }

    val RootstocksFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.RootstocksFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Solid soil horizon bar
            path(
                stroke = Ink,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(3.2f, 13.0f)
                lineTo(20.8f, 13.0f)
            }
            // Solid lower rootstock collar with crisp V-graft notch
            path(fill = Ink) {
                moveTo(9.3f, 13.1f)
                lineTo(9.3f, 8.2f)
                lineTo(12.0f, 10.3f)
                lineTo(14.7f, 8.2f)
                lineTo(14.7f, 13.1f)
                close()
            }
            // Solid upper scion wedge above V-graft notch
            path(fill = Ink) {
                moveTo(9.5f, 3.0f)
                lineTo(14.5f, 3.0f)
                lineTo(14.5f, 6.0f)
                lineTo(12.0f, 8.0f)
                lineTo(9.5f, 6.0f)
                close()
            }
            // Small bud sprout on scion
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(14.5f, 4.3f)
                lineTo(16.9f, 3.1f)
            }
            // Symmetrical bold branching root tendrils
            path(
                stroke = Ink,
                strokeLineWidth = 1.95f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 13.1f)
                lineTo(12.0f, 21.1f)
                moveTo(11.0f, 13.3f)
                quadTo(8.4f, 15.9f, 5.0f, 19.3f)
                moveTo(8.7f, 15.9f)
                quadTo(8.1f, 18.2f, 8.2f, 20.6f)
                moveTo(13.0f, 13.3f)
                quadTo(15.6f, 15.9f, 19.0f, 19.3f)
                moveTo(15.3f, 15.9f)
                quadTo(15.9f, 18.2f, 15.8f, 20.6f)
            }
        }.build()
    }

    // -------------------------------------------------------------------------
    // 4. SITE VISIT — Location pin over ground contour with nested inspection check
    // -------------------------------------------------------------------------
    val SiteVisitOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.SiteVisitOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Sleek map pin silhouette
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 2.7f)
                curveTo(15.55f, 2.7f, 18.4f, 5.55f, 18.4f, 9.1f)
                curveTo(18.4f, 13.3f, 12.0f, 19.0f, 12.0f, 19.0f)
                curveTo(12.0f, 19.0f, 5.6f, 13.3f, 5.6f, 9.1f)
                curveTo(5.6f, 5.55f, 8.45f, 2.7f, 12.0f, 2.7f)
                close()
            }
            // Inspection checkmark nested cleanly inside pin
            path(
                stroke = Ink,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 9.2f)
                lineTo(11.1f, 11.1f)
                lineTo(14.9f, 7.1f)
            }
            // Subtle orchard ground contour arc underneath
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5.2f, 19.6f)
                quadTo(12.0f, 22.3f, 18.8f, 19.6f)
            }
        }.build()
    }

    val SiteVisitFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.SiteVisitFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Solid map pin with EvenOdd cutout inspection checkmark
            path(
                fill = Ink,
                pathFillType = PathFillType.EvenOdd
            ) {
                // Pin outer path
                moveTo(12.0f, 2.5f)
                curveTo(15.65f, 2.5f, 18.6f, 5.45f, 18.6f, 9.1f)
                curveTo(18.6f, 13.4f, 12.0f, 19.2f, 12.0f, 19.2f)
                curveTo(12.0f, 19.2f, 5.4f, 13.4f, 5.4f, 9.1f)
                curveTo(5.4f, 5.45f, 8.35f, 2.5f, 12.0f, 2.5f)
                close()
                // Cutout checkmark polygon
                moveTo(8.55f, 9.25f)
                lineTo(9.75f, 8.05f)
                lineTo(11.15f, 9.45f)
                lineTo(14.35f, 6.25f)
                lineTo(15.55f, 7.45f)
                lineTo(11.15f, 11.85f)
                close()
            }
            // Ground contour arc beneath pin
            path(
                stroke = Ink,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5.0f, 19.6f)
                quadTo(12.0f, 22.4f, 19.0f, 19.6f)
            }
        }.build()
    }

    // -------------------------------------------------------------------------
    // 5. PRUNING — Authentic curved orchard secateurs / bypass pruning shears
    // -------------------------------------------------------------------------
    val PruningOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.PruningOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Upper hooked cutting blade (convex spine, curved sharp tip)
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.8f, 11.6f)
                curveTo(13.2f, 7.0f, 16.0f, 4.0f, 20.0f, 3.6f)
                curveTo(18.5f, 6.6f, 16.1f, 9.2f, 12.8f, 11.5f)
            }
            // Lower counter-blade / hooked anvil jaw
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.8f, 12.0f)
                curveTo(15.8f, 11.2f, 18.6f, 9.6f, 19.8f, 7.4f)
                curveTo(17.9f, 7.4f, 16.0f, 8.2f, 14.3f, 9.6f)
            }
            // Upper ergonomic curved handle
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.8f, 12.2f)
                curveTo(7.4f, 12.2f, 4.6f, 13.8f, 3.6f, 16.6f)
            }
            // Lower ergonomic curved handle
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.8f, 13.2f)
                curveTo(11.2f, 16.8f, 9.8f, 19.4f, 7.4f, 20.8f)
            }
            // Subtle curved spring between handles
            path(
                stroke = Ink,
                strokeLineWidth = 1.55f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7.2f, 14.6f)
                quadTo(8.5f, 16.2f, 9.6f, 17.4f)
            }
            // Pivot rivet circle
            path(
                stroke = Ink,
                strokeLineWidth = 1.6f
            ) {
                moveTo(11.8f, 10.6f)
                curveTo(12.68f, 10.6f, 13.4f, 11.32f, 13.4f, 12.2f)
                curveTo(13.4f, 13.08f, 12.68f, 13.8f, 11.8f, 13.8f)
                curveTo(10.92f, 13.8f, 10.2f, 13.08f, 10.2f, 12.2f)
                curveTo(10.2f, 11.32f, 10.92f, 10.6f, 11.8f, 10.6f)
                close()
            }
        }.build()
    }

    val PruningFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.PruningFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Solid hooked bypass cutting blade
            path(fill = Ink) {
                moveTo(10.8f, 11.5f)
                curveTo(12.2f, 6.4f, 15.6f, 3.4f, 20.3f, 3.1f)
                curveTo(18.6f, 6.9f, 15.8f, 9.8f, 12.2f, 12.2f)
                close()
            }
            // Solid lower counter-blade jaw
            path(fill = Ink) {
                moveTo(12.4f, 12.4f)
                curveTo(15.6f, 11.6f, 18.8f, 10.2f, 20.2f, 7.6f)
                curveTo(17.7f, 7.6f, 15.4f, 8.7f, 13.6f, 10.4f)
                close()
            }
            // Solid curved ergonomic handles with crisp pivot hub
            path(
                fill = Ink,
                pathFillType = PathFillType.EvenOdd
            ) {
                // Upper handle body
                moveTo(11.4f, 10.8f)
                curveTo(7.4f, 10.8f, 4.2f, 12.7f, 3.0f, 16.0f)
                curveTo(2.7f, 16.8f, 3.6f, 17.6f, 4.4f, 17.1f)
                curveTo(5.8f, 15.0f, 8.0f, 13.6f, 11.2f, 13.6f)
                close()
                // Lower handle body
                moveTo(13.2f, 12.2f)
                curveTo(12.8f, 16.4f, 11.1f, 19.6f, 8.0f, 21.3f)
                curveTo(7.2f, 21.7f, 6.3f, 20.8f, 6.8f, 20.0f)
                curveTo(8.9f, 18.1f, 10.2f, 15.6f, 10.5f, 12.4f)
                close()
            }
            // Center pivot hub with EvenOdd rivet hole
            path(
                fill = Ink,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(11.8f, 10.0f)
                curveTo(13.02f, 10.0f, 14.0f, 10.98f, 14.0f, 12.2f)
                curveTo(14.0f, 13.42f, 13.02f, 14.4f, 11.8f, 14.4f)
                curveTo(10.58f, 14.4f, 9.6f, 13.42f, 9.6f, 12.2f)
                curveTo(9.6f, 10.98f, 10.58f, 10.0f, 11.8f, 10.0f)
                close()
                moveTo(11.8f, 11.35f)
                curveTo(12.27f, 11.35f, 12.65f, 11.73f, 12.65f, 12.2f)
                curveTo(12.65f, 12.67f, 12.27f, 13.05f, 11.8f, 13.05f)
                curveTo(11.33f, 13.05f, 10.95f, 12.67f, 10.95f, 12.2f)
                curveTo(10.95f, 11.73f, 11.33f, 11.35f, 11.8f, 11.35f)
                close()
            }
            // Crisp handle spring
            path(
                stroke = Ink,
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7.1f, 14.6f)
                quadTo(8.5f, 16.3f, 9.7f, 17.5f)
            }
        }.build()
    }

    // -------------------------------------------------------------------------
    // 6. GARDEN PLANNING — Orchard blueprint corner frame + rows + symmetrical tree
    // -------------------------------------------------------------------------
    val GardenPlanningOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.GardenPlanningOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Blueprint corner brackets
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top-left
                moveTo(3.0f, 6.8f)
                lineTo(3.0f, 4.0f)
                quadTo(3.0f, 3.0f, 4.0f, 3.0f)
                lineTo(6.8f, 3.0f)
                // Top-right
                moveTo(17.2f, 3.0f)
                lineTo(20.0f, 3.0f)
                quadTo(21.0f, 3.0f, 21.0f, 4.0f)
                lineTo(21.0f, 6.8f)
                // Bottom-left
                moveTo(3.0f, 17.2f)
                lineTo(3.0f, 20.0f)
                quadTo(3.0f, 21.0f, 4.0f, 21.0f)
                lineTo(6.8f, 21.0f)
                // Bottom-right
                moveTo(17.2f, 21.0f)
                lineTo(20.0f, 21.0f)
                quadTo(21.0f, 21.0f, 21.0f, 20.0f)
                lineTo(21.0f, 17.2f)
            }
            // Symmetrical orchard tree canopy
            path(
                stroke = Ink,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 5.4f)
                curveTo(14.5f, 5.4f, 16.5f, 7.2f, 16.7f, 9.6f)
                curveTo(17.6f, 10.2f, 18.0f, 11.2f, 17.6f, 12.2f)
                curveTo(17.2f, 13.2f, 16.2f, 13.8f, 15.0f, 13.8f)
                lineTo(9.0f, 13.8f)
                curveTo(7.8f, 13.8f, 6.8f, 13.2f, 6.4f, 12.2f)
                curveTo(6.0f, 11.2f, 6.4f, 10.2f, 7.3f, 9.6f)
                curveTo(7.5f, 7.2f, 9.5f, 5.4f, 12.0f, 5.4f)
                close()
            }
            // Tree trunk
            path(
                stroke = Ink,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12.0f, 13.8f)
                lineTo(12.0f, 18.4f)
            }
            // Structured orchard planting rows
            path(
                stroke = Ink,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6.2f, 18.4f)
                lineTo(17.8f, 18.4f)
                moveTo(6.2f, 16.2f)
                lineTo(8.6f, 16.2f)
                moveTo(15.4f, 16.2f)
                lineTo(17.8f, 16.2f)
            }
        }.build()
    }

    val GardenPlanningFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "AgriNav.GardenPlanningFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Blueprint corner brackets
            path(
                stroke = Ink,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.9f, 7.0f)
                lineTo(2.9f, 4.0f)
                quadTo(2.9f, 2.9f, 4.0f, 2.9f)
                lineTo(7.0f, 2.9f)
                moveTo(17.0f, 2.9f)
                lineTo(20.0f, 2.9f)
                quadTo(21.1f, 2.9f, 21.1f, 4.0f)
                lineTo(21.1f, 7.0f)
                moveTo(2.9f, 17.0f)
                lineTo(2.9f, 20.0f)
                quadTo(2.9f, 21.1f, 4.0f, 21.1f)
                lineTo(7.0f, 21.1f)
                moveTo(17.0f, 21.1f)
                lineTo(20.0f, 21.1f)
                quadTo(21.1f, 21.1f, 21.1f, 20.0f)
                lineTo(21.1f, 17.0f)
            }
            // Filled symmetrical orchard tree canopy with subtle negative-space fruit cutouts
            path(
                fill = Ink,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(12.0f, 5.2f)
                curveTo(14.7f, 5.2f, 16.8f, 7.1f, 17.0f, 9.6f)
                curveTo(17.9f, 10.2f, 18.3f, 11.3f, 17.9f, 12.4f)
                curveTo(17.5f, 13.4f, 16.4f, 14.1f, 15.1f, 14.1f)
                lineTo(8.9f, 14.1f)
                curveTo(7.6f, 14.1f, 6.5f, 13.4f, 6.1f, 12.4f)
                curveTo(5.7f, 11.3f, 6.1f, 10.2f, 7.0f, 9.6f)
                curveTo(7.2f, 7.1f, 9.3f, 5.2f, 12.0f, 5.2f)
                close()
                // Subtle fruit dot cutout left
                moveTo(10.0f, 9.6f)
                curveTo(10.55f, 9.6f, 11.0f, 10.05f, 11.0f, 10.6f)
                curveTo(11.0f, 11.15f, 10.55f, 11.6f, 10.0f, 11.6f)
                curveTo(9.45f, 11.6f, 9.0f, 11.15f, 9.0f, 10.6f)
                curveTo(9.0f, 10.05f, 9.45f, 9.6f, 10.0f, 9.6f)
                close()
                // Subtle fruit dot cutout right
                moveTo(14.0f, 8.6f)
                curveTo(14.55f, 8.6f, 15.0f, 9.05f, 15.0f, 9.6f)
                curveTo(15.0f, 10.15f, 14.55f, 10.6f, 14.0f, 10.6f)
                curveTo(13.45f, 10.6f, 13.0f, 10.15f, 13.0f, 9.6f)
                curveTo(13.0f, 9.05f, 13.45f, 8.6f, 14.0f, 8.6f)
                close()
            }
            // Sturdy tree trunk
            path(
                stroke = Ink,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12.0f, 14.0f)
                lineTo(12.0f, 18.4f)
            }
            // Structured orchard planting rows
            path(
                stroke = Ink,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6.0f, 18.5f)
                lineTo(18.0f, 18.5f)
                moveTo(6.0f, 16.2f)
                lineTo(8.5f, 16.2f)
                moveTo(15.5f, 16.2f)
                lineTo(18.0f, 16.2f)
            }
        }.build()
    }
}
