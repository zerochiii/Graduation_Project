package com.example.graduationproject.family

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.example.graduationproject.R
import com.example.graduationproject.assessment.AssessmentCompletionMedal
import com.example.graduationproject.ui.theme.FitCareVisualTokens

internal enum class FamilyIllustrationType {
    EMPTY,
    LOADING,
    ERROR,
    BINDING
}

/**
 * Displays the approved Phase A V2 artwork without cropping or stretching it.
 * Screen text already communicates the state, so these images are decorative
 * and intentionally excluded from accessibility traversal.
 */
@Composable
internal fun FamilyStatusIllustration(
    type: FamilyIllustrationType,
    modifier: Modifier = Modifier
) {
    when (type) {
        FamilyIllustrationType.EMPTY -> ApprovedIllustration(
            drawableRes = R.drawable.fitcare_illustration_empty,
            modifier = modifier
        )
        FamilyIllustrationType.ERROR -> ApprovedIllustration(
            drawableRes = R.drawable.fitcare_illustration_error,
            modifier = modifier
        )
        FamilyIllustrationType.BINDING -> ApprovedIllustration(
            drawableRes = R.drawable.fitcare_illustration_binding,
            modifier = modifier
        )
        FamilyIllustrationType.LOADING -> Box(
            modifier = modifier.clearAndSetSemantics { },
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = FitCareVisualTokens.ActionOrange,
                trackColor = FitCareVisualTokens.SurfaceCream,
                strokeWidth = 7.dp,
                modifier = Modifier.fillMaxSize(0.34f)
            )
        }
    }
}

@Composable
internal fun FamilySuccessMedal(modifier: Modifier = Modifier) {
    AssessmentCompletionMedal(modifier)
}

@Composable
internal fun FitCareEmptyIllustration(modifier: Modifier = Modifier) {
    ApprovedIllustration(R.drawable.fitcare_illustration_empty, modifier)
}

@Composable
internal fun FitCareErrorIllustration(modifier: Modifier = Modifier) {
    ApprovedIllustration(R.drawable.fitcare_illustration_error, modifier)
}

@Composable
internal fun FitCareBindingIllustration(modifier: Modifier = Modifier) {
    ApprovedIllustration(R.drawable.fitcare_illustration_binding, modifier)
}

@Composable
internal fun FitCareSuccessIllustration(modifier: Modifier = Modifier) {
    FamilySuccessMedal(modifier)
}

@Composable
internal fun FamilyRoleIllustration(
    family: Boolean,
    modifier: Modifier = Modifier
) {
    ApprovedIllustration(
        drawableRes = if (family) {
            R.drawable.fitcare_illustration_family
        } else {
            R.drawable.fitcare_illustration_elder
        },
        modifier = modifier
    )
}

@Composable
internal fun FitCareElderIllustration(modifier: Modifier = Modifier) {
    ApprovedIllustration(R.drawable.fitcare_illustration_elder, modifier)
}

@Composable
internal fun FitCareFamilyIllustration(modifier: Modifier = Modifier) {
    ApprovedIllustration(R.drawable.fitcare_illustration_family, modifier)
}

@Composable
private fun ApprovedIllustration(
    @DrawableRes drawableRes: Int,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(drawableRes),
        contentDescription = null,
        modifier = modifier.clearAndSetSemantics { },
        contentScale = ContentScale.Fit
    )
}
