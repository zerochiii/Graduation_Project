package com.example.graduationproject.family

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.SystemClock
import android.provider.MediaStore
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.graduationproject.ui.screens.RegisterScreen
import com.example.graduationproject.ui.screens.RegistrationRole
import com.example.graduationproject.ui.theme.GraduationProjectTheme
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhaseBIllustrationScreenshotTest {
    @Test
    fun registrationElderSelected() = capture("REGISTRATION_ELDER") {
        RegisterScreen(initialRole = RegistrationRole.ELDER)
    }

    @Test
    fun registrationFamilySelected() = capture("REGISTRATION_FAMILY") {
        RegisterScreen(initialRole = RegistrationRole.FAMILY)
    }

    @Test
    fun familyHomeEmpty() = capture("FAMILY_HOME_EMPTY") {
        FamilyHomeContent(
            displayName = "測試家屬",
            state = FamilyHomeUiState.Empty,
            onRetry = {},
            onOpenElder = {},
            onBindElder = {},
            onOpenSettings = {}
        )
    }

    @Test
    fun familyHomeError() = capture("FAMILY_HOME_ERROR") {
        FamilyHomeContent(
            displayName = "測試家屬",
            state = FamilyHomeUiState.Error("隔離渲染測試"),
            onRetry = {},
            onOpenElder = {},
            onBindElder = {},
            onOpenSettings = {}
        )
    }

    @Test
    fun familyHomeLoading() = capture("FAMILY_HOME_LOADING") {
        FamilyHomeContent(
            displayName = "測試家屬",
            state = FamilyHomeUiState.Loading,
            onRetry = {},
            onOpenElder = {},
            onBindElder = {},
            onOpenSettings = {}
        )
    }

    @Test
    fun familyBindingEmptyForm() = capture("FAMILY_BINDING_EMPTY") {
        BindElderContent(
            form = FamilyBindFormState(),
            uiState = FamilyBindUiState.Idle,
            onCodeChange = {},
            onRelationshipSelected = {},
            onSubmit = {},
            onNavigateBack = {}
        )
    }

    @Test
    fun familyBindingKeyboard() = capture(
        name = "FAMILY_BINDING_KEYBOARD",
        afterRender = { instrumentation ->
            val metrics = instrumentation.targetContext.resources.displayMetrics
            val x = metrics.widthPixels * 0.5f
            val y = metrics.heightPixels * 0.46f
            val downTime = SystemClock.uptimeMillis()
            instrumentation.sendPointerSync(
                MotionEvent.obtain(
                    downTime,
                    downTime,
                    MotionEvent.ACTION_DOWN,
                    x,
                    y,
                    0
                )
            )
            instrumentation.sendPointerSync(
                MotionEvent.obtain(
                    downTime,
                    SystemClock.uptimeMillis(),
                    MotionEvent.ACTION_UP,
                    x,
                    y,
                    0
                )
            )
            instrumentation.waitForIdleSync()
            Thread.sleep(500)
        }
    ) {
        BindElderContent(
            form = FamilyBindFormState(),
            uiState = FamilyBindUiState.Idle,
            onCodeChange = {},
            onRelationshipSelected = {},
            onSubmit = {},
            onNavigateBack = {}
        )
    }

    @Test
    fun elderBindingAvailable() = capture("ELDER_BINDING_AVAILABLE") {
        ElderFamilyBindingScreen(
            state = ElderBindingCodeUiState.Available("A7K4M9Q2"),
            onCopyCode = {},
            onNavigateBack = {}
        )
    }

    @Test
    fun familyBindingSuccessConcept() = capture("FAMILY_BINDING_SUCCESS_CONCEPT") {
        Box(Modifier.fillMaxSize()) {
            FamilyBindingSuccessDialog(onAcknowledge = {})
        }
    }

    private fun capture(
        name: String,
        afterRender: ((android.app.Instrumentation) -> Unit)? = null,
        content: @androidx.compose.runtime.Composable () -> Unit
    ) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    GraduationProjectTheme { content() }
                }
            }
            instrumentation.waitForIdleSync()
            Thread.sleep(250)
            afterRender?.invoke(instrumentation)

            val context = instrumentation.targetContext
            val metrics = context.resources.displayMetrics
            val fontScale = context.resources.configuration.fontScale
            val configuration = String.format(
                Locale.US,
                "%dx%d_Font%.1f",
                metrics.widthPixels,
                metrics.heightPixels,
                fontScale
            )
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "${name}_${configuration}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/FitCareFinalLayoutV2")
            }
            val uri = checkNotNull(
                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            )
            val bitmap = instrumentation.uiAutomation.takeScreenshot()
            try {
                checkNotNull(context.contentResolver.openOutputStream(uri)).use { stream ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
                }
            } finally {
                bitmap.recycle()
            }
        }
    }
}
