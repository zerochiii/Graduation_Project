package com.example.graduationproject.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Local visual tokens for the FitCare family V2.3 visual-alignment pass.
 *
 * These tokens are intentionally not wired into [GraduationProjectTheme] yet so
 * existing elder, training, chat, survey, and reward screens keep their current
 * appearance while the shared visual language is validated.
 */
internal object FitCareVisualTokens {
    val Canvas = Color(0xFFFFFBF6)
    val SurfaceWarm = Color(0xFFFFFBF6)
    val SurfaceCream = Color(0xFFFFF4E9)
    val SurfaceElevated = Color(0xFFFFFFFF)

    val BrandOrange = Color(0xFFFF8A65)

    // V2.3 primary action color. It is reserved for large/bold CTA labels.
    val ActionOrange = Color(0xFFE85D2A)
    // Darker companion for smaller orange text and outlined controls on light surfaces.
    val ActionOrangeText = Color(0xFFB74418)

    val TextPrimary = Color(0xFF0B2D45)
    val TextSecondary = Color(0xFF70757B)

    // Family screens share the FitCare orange brand. Role identity is conveyed
    // by text and people/group iconography rather than a separate purple theme.
    val FamilyAccent = ActionOrange
    val FamilyContainer = SurfaceCream
    val SupportTeal = Color(0xFF2F7D75)

    val PaleBlue = Color(0xFFE3F2FD)
    val PaleGreen = Color(0xFFEAF5E9)
    val RiskLow = Color(0xFF2E7D5B)
    val RiskLowContainer = Color(0xFFE7F5EE)
    val RiskMedium = Color(0xFF9A6700)
    val RiskMediumContainer = Color(0xFFFFF3D6)
    val RiskHigh = Color(0xFFB53A45)
    val RiskHighContainer = Color(0xFFFCEBED)
    val RiskUnknown = Color(0xFF6D6674)
    val RiskUnknownContainer = Color(0xFFF0EDF2)
}
