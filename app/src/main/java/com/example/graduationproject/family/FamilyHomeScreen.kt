package com.example.graduationproject.family

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.graduationproject.profile.AvatarSource
import com.example.graduationproject.profile.DEFAULT_PROFILE_AVATAR_COLOR_ID
import com.example.graduationproject.profile.DEFAULT_PROFILE_AVATAR_ID
import com.example.graduationproject.ui.components.ProfileAvatar
import com.example.graduationproject.ui.theme.FitCareVisualTokens
import com.example.graduationproject.ui.theme.GraduationProjectTheme
import java.text.SimpleDateFormat
import java.util.Locale

internal val FamilyPurple = FitCareVisualTokens.FamilyAccent
internal val FamilyPurpleLight = FitCareVisualTokens.FamilyContainer
internal val FamilyBackground = FitCareVisualTokens.Canvas
internal val FamilyText = FitCareVisualTokens.TextPrimary
internal val FamilyTextSecondary = FitCareVisualTokens.TextSecondary
private val FamilySurfaceWarm = FitCareVisualTokens.SurfaceWarm
private val FamilySurfaceCream = FitCareVisualTokens.SurfaceCream
private val FamilySurfaceElevated = FitCareVisualTokens.SurfaceElevated
private val FamilyBrandOrange = FitCareVisualTokens.BrandOrange
private val FamilyActionOrange = FitCareVisualTokens.ActionOrange
private val FamilyActionOrangeText = FitCareVisualTokens.ActionOrangeText
internal val RiskSafe = FitCareVisualTokens.RiskLow
private val RiskSafeBackground = FitCareVisualTokens.RiskLowContainer
internal val RiskWarning = FitCareVisualTokens.RiskHigh
private val RiskWarningBackground = FitCareVisualTokens.RiskHighContainer
private val RiskUnknown = FitCareVisualTokens.RiskUnknown
private val RiskUnknownBackground = FitCareVisualTokens.RiskUnknownContainer

@Composable
fun FamilyHomeScreen(
    accountId: Int,
    displayName: String,
    viewModel: FamilyHomeViewModel,
    refreshRequest: Int = 0,
    onBindElder: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedElderIndex by rememberSaveable(accountId) { mutableStateOf<Int?>(null) }

    LaunchedEffect(accountId) {
        selectedElderIndex = null
        viewModel.bindAccount(accountId)
    }

    LaunchedEffect(refreshRequest) {
        if (refreshRequest > 0) viewModel.refresh()
    }

    val selectedIndex = selectedElderIndex
    if (selectedIndex != null) {
        val elder = (state as? FamilyHomeUiState.Content)?.elders?.getOrNull(selectedIndex)
        if (elder == null) {
            ElderUnavailableScreen(onBack = { selectedElderIndex = null })
        } else {
            ElderDetailScreen(elder = elder, onBack = { selectedElderIndex = null })
        }
        return
    }

    FamilyHomeContent(
        displayName = displayName,
        state = state,
        onRetry = viewModel::retry,
        onOpenElder = { selectedElderIndex = it },
        onBindElder = onBindElder,
        onOpenSettings = onOpenSettings
    )
}

@Composable
internal fun FamilyHomeContent(
    displayName: String,
    state: FamilyHomeUiState,
    onRetry: () -> Unit,
    onOpenElder: (Int) -> Unit,
    onBindElder: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(
        containerColor = FamilyBackground,
        bottomBar = {
            NavigationBar(containerColor = FamilySurfaceWarm) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Rounded.Home, "首頁") },
                    label = { Text("首頁") },
                    colors = familyNavigationColors()
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenSettings,
                    icon = { Icon(Icons.Rounded.Settings, "設定") },
                    label = { Text("設定") },
                    colors = familyNavigationColors()
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (state) {
                FamilyHomeUiState.Loading -> FamilyLoading()
                FamilyHomeUiState.Empty -> FamilyEmpty(displayName, onBindElder)
                is FamilyHomeUiState.Error -> FamilyError(onRetry)
                is FamilyHomeUiState.Content -> FamilyElderList(
                    displayName = displayName,
                    elders = state.elders,
                    onOpenElder = onOpenElder,
                    onBindElder = onBindElder
                )
            }
        }
    }
}

@Composable
private fun FamilyElderList(
    displayName: String,
    elders: List<FamilyElderSummary>,
    onOpenElder: (Int) -> Unit,
    onBindElder: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("您好，${displayName.ifBlank { "家屬" }}！", color = FamilyText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("一起關心家人的健康吧！", color = FamilyTextSecondary, fontSize = 16.sp)
        }
        item { BoundElderCountCard(elders.size) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("已綁定的長輩", modifier = Modifier.weight(1f), color = FamilyText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onBindElder, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Add, null, tint = FamilyActionOrangeText)
                    Spacer(Modifier.width(4.dp))
                    Text("新增", color = FamilyActionOrangeText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        itemsIndexed(elders) { index, elder ->
            FamilyElderCard(elder = elder, onClick = { onOpenElder(index) })
        }
    }
}

@Composable
private fun BoundElderCountCard(count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = FamilySurfaceCream),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = FamilySurfaceElevated) {
                Icon(Icons.Rounded.Groups, null, tint = FamilyActionOrange, modifier = Modifier.padding(10.dp).size(27.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text("已綁定長輩", modifier = Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = FamilyText)
            Text(
                "$count 位",
                modifier = Modifier.widthIn(min = 54.dp),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = FamilyActionOrange,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun FamilyElderCard(elder: FamilyElderSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "查看${elder.displayName}的詳細資料" },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = FamilySurfaceElevated),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(
                    avatarSource = AvatarSource.Preset(DEFAULT_PROFILE_AVATAR_ID),
                    avatarColorId = DEFAULT_PROFILE_AVATAR_COLOR_ID,
                    size = 58.dp,
                    contentDescription = "${elder.displayName}的預設頭像"
                )
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(elder.displayName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FamilyText, maxLines = 2)
                    elder.realName?.let { Text(it, fontSize = 14.sp, color = FamilyTextSecondary, maxLines = 1) }
                    Spacer(Modifier.height(3.dp))
                    Text("最近評估：${formatAssessmentDate(elder.testDate)}", fontSize = 12.sp, lineHeight = 17.sp, color = FamilyTextSecondary, maxLines = 2)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "查看${elder.displayName}詳細資料", tint = FamilyTextSecondary, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FamilyHealthInfoCard(
                    icon = Icons.Rounded.Assessment,
                    label = "SPPB 分數",
                    value = elder.sppbScore?.let { "$it / 12" } ?: "尚無資料",
                    foreground = FamilyActionOrange,
                    background = FamilySurfaceCream,
                    modifier = Modifier.weight(1f)
                )
                val (riskLabel, riskForeground, riskBackground) = riskVisual(elder.hasFallRisk)
                FamilyHealthInfoCard(
                    icon = Icons.Rounded.HealthAndSafety,
                    label = "跌倒風險",
                    value = riskLabel,
                    foreground = riskForeground,
                    background = riskBackground,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FamilyHealthInfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    foreground: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.heightIn(min = 90.dp), color = background, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = foreground, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, color = FamilyText, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            }
            Spacer(Modifier.height(8.dp))
            Text(value, color = foreground, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

private fun riskVisual(risk: Boolean?): Triple<String, Color, Color> = when (risk) {
    false -> Triple("低風險", RiskSafe, RiskSafeBackground)
    true -> Triple("需留意", RiskWarning, RiskWarningBackground)
    null -> Triple("尚未評估", RiskUnknown, RiskUnknownBackground)
}

@Composable
private fun RiskChip(risk: Boolean?, modifier: Modifier = Modifier) {
    val (shortLabel, foreground, background) = riskVisual(risk)
    val label = "跌倒風險：$shortLabel"
    Surface(modifier, color = background, shape = RoundedCornerShape(14.dp)) {
        Text(label, Modifier.padding(horizontal = 10.dp, vertical = 10.dp), color = foreground, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable private fun FamilyLoading() = StateMessage(FamilyIllustrationType.LOADING, "載入長輩資料中…", "請稍候")

@Composable
private fun FamilyHomeHeader(displayName: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            "您好，${displayName.ifBlank { "家屬" }}！",
            color = FamilyText,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text("一起關心家人的健康吧！", color = FamilyTextSecondary, fontSize = 16.sp)
    }
}

@Composable
private fun FamilyHomeStateContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

@Composable
private fun FamilyEmpty(displayName: String, onBindElder: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        FamilyHomeHeader(displayName)
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val illustrationHeight = (maxHeight * 0.30f).coerceIn(120.dp, 190.dp)
            FamilyHomeStateContainer(modifier = Modifier.fillMaxSize()) {
                FitCareEmptyIllustration(Modifier.fillMaxWidth().height(illustrationHeight))
                Text("目前尚未綁定長輩", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = FamilyText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("輸入長輩提供的綁定碼，\n即可開始關心家人的健康狀況！", fontSize = 16.sp, lineHeight = 24.sp, color = FamilyTextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onBindElder,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyActionOrange),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Rounded.Link, null)
                    Spacer(Modifier.width(8.dp))
                    Text("綁定新長輩", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
@Composable private fun FamilyError(onRetry: () -> Unit) = StateMessage(
    FamilyIllustrationType.ERROR,
    "無法取得長輩資料",
    "目前無法連線至服務，請稍後再試。",
    action = {
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), colors = ButtonDefaults.buttonColors(containerColor = FamilyActionOrange), shape = RoundedCornerShape(18.dp)) {
            Icon(Icons.Rounded.Refresh, null)
            Spacer(Modifier.width(8.dp))
            Text("重新整理", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
)

@Composable
private fun StateMessage(illustration: FamilyIllustrationType, title: String, message: String, action: (@Composable () -> Unit)? = null) {
    FamilyHomeStateContainer(modifier = Modifier.fillMaxSize()) {
        FamilyStatusIllustration(illustration, Modifier.fillMaxWidth().height(190.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = FamilyText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(message, fontSize = 16.sp, color = FamilyTextSecondary, textAlign = TextAlign.Center)
        action?.let { Spacer(Modifier.height(22.dp)); it() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ElderDetailScreen(
    elder: FamilyElderSummary,
    onBack: () -> Unit,
    initialTab: Int = 0
) {
    var selectedTab by rememberSaveable(elder.displayName, elder.testDate, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, 3))
    }
    val tabs = listOf("總覽", "能力雷達", "評估紀錄", "訓練紀錄")
    Scaffold(
        containerColor = FamilyBackground,
        topBar = {
            Surface(color = FamilySurfaceCream, shadowElevation = 1.dp) {
                Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回家屬首頁", tint = FamilyText) }
                    Text(elder.displayName, color = FamilyText, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = FamilySurfaceWarm,
                contentColor = FamilyActionOrange,
                edgePadding = 8.dp,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color = FamilyActionOrange
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }, modifier = Modifier.heightIn(min = 54.dp), text = {
                        Text(title, fontSize = 14.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                    })
                }
            }
            when (selectedTab) {
                0 -> ElderOverview(elder)
                1 -> ElderRadarContent()
                2 -> AssessmentHistoryPlaceholder(elder)
                else -> TrainingStatusPlaceholder()
            }
        }
    }
}

@Composable
private fun ElderProfileSummary(elder: FamilyElderSummary) {
    Row(Modifier.fillMaxWidth().background(FamilySurfaceElevated).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatar(
            avatarSource = AvatarSource.Preset(DEFAULT_PROFILE_AVATAR_ID),
            avatarColorId = DEFAULT_PROFILE_AVATAR_COLOR_ID,
            size = 76.dp,
            contentDescription = "${elder.displayName}的預設頭像"
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(elder.displayName, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = FamilyText)
            elder.realName?.let { Text(it, fontSize = 16.sp, color = FamilyTextSecondary) }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.85f)) { RiskChip(elder.hasFallRisk) }
        }
    }
}

@Composable
private fun ElderOverview(elder: FamilyElderSummary) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { LatestAssessmentCard(elder) }
        item {
            SectionCard("活動建議") {
                Row(verticalAlignment = Alignment.Top) {
                    Surface(shape = CircleShape, color = Color(0xFFFFF0D6)) {
                        Icon(Icons.Rounded.Lightbulb, null, tint = Color(0xFFF5A300), modifier = Modifier.padding(10.dp).size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("請依長輩目前的訓練手冊與專業建議安排活動，並留意居家環境安全。", fontSize = 16.sp, color = FamilyTextSecondary, lineHeight = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun ElderRadarContent() {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { SectionCard("體能能力分析") { ElderAbilityRadarChart(metrics = null) } }
    }
}

@Composable
private fun LatestAssessmentCard(elder: FamilyElderSummary) {
    SectionCard("最新評估結果") {
        elder.realName?.let {
            Text(it, fontSize = 15.sp, color = FamilyTextSecondary)
            Spacer(Modifier.height(10.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FamilyHealthInfoCard(
                icon = Icons.Rounded.Assessment,
                label = "SPPB 分數",
                value = elder.sppbScore?.let { "$it 分" } ?: "尚無資料",
                foreground = FamilyActionOrange,
                background = FitCareVisualTokens.PaleBlue,
                modifier = Modifier.weight(1f)
            )
            val (riskLabel, riskColor, riskBackground) = riskVisual(elder.hasFallRisk)
            FamilyHealthInfoCard(
                icon = Icons.Rounded.HealthAndSafety,
                label = "跌倒風險",
                value = riskLabel,
                foreground = riskColor,
                background = riskBackground,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, null, tint = FamilyTextSecondary, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
            Text("評估日期：${formatAssessmentDate(elder.testDate)}", fontSize = 15.sp, color = FamilyTextSecondary)
        }
    }
}

@Composable
private fun AssessmentHistoryPlaceholder(elder: FamilyElderSummary) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (elder.sppbScore != null) item { LatestAssessmentCard(elder) }
        item { PlaceholderCard(Icons.Rounded.Assessment, "評估紀錄", "完整評估紀錄將於資料服務支援後顯示。") }
    }
}

@Composable
private fun TrainingStatusPlaceholder() {
    Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.TopCenter) {
        PlaceholderCard(Icons.Rounded.SportsGymnastics, "訓練狀況", "目前尚未提供家屬端的訓練摘要資料。\n後續服務支援後，即可在此查看長輩的訓練計畫與完成狀況。")
    }
}

@Composable
private fun PlaceholderCard(icon: ImageVector, title: String, message: String) {
    SectionCard(title) {
        Icon(icon, null, tint = FamilyPurple, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(14.dp))
        Text(message, fontSize = 16.sp, color = FamilyTextSecondary, lineHeight = 24.sp)
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), RoundedCornerShape(22.dp), CardDefaults.cardColors(FamilySurfaceElevated), CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(20.dp)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FamilyText)
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun ElderUnavailableScreen(onBack: () -> Unit) {
    Scaffold(containerColor = FamilyBackground) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.Shield, null, tint = FamilyPurple, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(18.dp))
            Text("無法顯示長輩資料", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("資料可能已更新，請返回家屬首頁重新載入。", color = FamilyTextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = FamilyActionOrange)) { Text("返回家屬首頁") }
        }
    }
}

@Composable
private fun familyNavigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = FamilyPurple,
    selectedTextColor = FamilyPurple,
    indicatorColor = FamilyPurpleLight,
    unselectedIconColor = FamilyTextSecondary,
    unselectedTextColor = FamilyTextSecondary
)

internal fun formatAssessmentDate(value: String?): String {
    val source = value?.trim()?.takeIf { it.isNotEmpty() } ?: return "尚無評估日期"
    val datePart = source.take(10)
    val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(datePart) }.getOrNull() ?: return source
    return SimpleDateFormat("yyyy/MM/dd", Locale.US).format(parsed)
}

private val previewElder = FamilyElderSummary("王奶奶", "王麗華", 10, false, "2026-10-20 09:30:00")

@Preview(name = "Family Loading", showBackground = true) @Composable private fun FamilyLoadingPreview() = GraduationProjectTheme { FamilyHomeContent("林小姐", FamilyHomeUiState.Loading, {}, {}, {}, {}) }
@Preview(name = "Family One Elder", showBackground = true, widthDp = 360, heightDp = 800) @Composable private fun FamilyOnePreview() = GraduationProjectTheme { FamilyHomeContent("林小姐", FamilyHomeUiState.Content(listOf(previewElder)), {}, {}, {}, {}) }
@Preview(name = "Family One Elder - Small Screen Large Text", showBackground = true, widthDp = 300, heightDp = 533, fontScale = 1.3f)
@Composable private fun FamilyOneLargeTextPreview() = GraduationProjectTheme { FamilyHomeContent("林小姐", FamilyHomeUiState.Content(listOf(previewElder)), {}, {}, {}, {}) }
@Preview(name = "Family Two Elders", showBackground = true) @Composable private fun FamilyTwoPreview() = GraduationProjectTheme {
    FamilyHomeContent(
        "林小姐",
        FamilyHomeUiState.Content(
            listOf(
                previewElder,
                previewElder.copy(
                    displayName = "陳爺爺",
                    realName = null,
                    sppbScore = null,
                    hasFallRisk = null,
                    testDate = null
                )
            )
        ),
        {},
        {},
        {},
        {}
    )
}
@Preview(name = "Family Multiple Elders", showBackground = true) @Composable private fun FamilyMultiplePreview() = GraduationProjectTheme {
    FamilyHomeContent("林小姐", FamilyHomeUiState.Content(listOf(previewElder, previewElder.copy(displayName = "陳爺爺", realName = null, sppbScore = null, hasFallRisk = null, testDate = null), previewElder.copy(displayName = "李阿姨", sppbScore = 5, hasFallRisk = true), previewElder.copy(displayName = "張叔叔", realName = null, sppbScore = 8))), {}, {}, {}, {})
}
@Preview(name = "Family Empty", showBackground = true) @Composable private fun FamilyEmptyPreview() = GraduationProjectTheme { FamilyHomeContent("林小姐", FamilyHomeUiState.Empty, {}, {}, {}, {}) }
@Preview(name = "Family Error", showBackground = true) @Composable private fun FamilyErrorPreview() = GraduationProjectTheme { FamilyHomeContent("林小姐", FamilyHomeUiState.Error("preview"), {}, {}, {}, {}) }
@Preview(name = "Elder Detail", showBackground = true) @Composable private fun ElderDetailPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder, {}) }
@Preview(name = "Elder Detail Missing Assessment", showBackground = true) @Composable private fun ElderDetailMissingPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder.copy(sppbScore = null, hasFallRisk = null, testDate = null), {}) }
@Preview(name = "Elder Detail Fall Risk", showBackground = true) @Composable private fun ElderDetailRiskPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder.copy(hasFallRisk = true), {}) }
@Preview(name = "Elder Detail Radar", showBackground = true) @Composable private fun ElderDetailRadarPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder, {}, initialTab = 1) }
@Preview(name = "Elder Detail Assessment History", showBackground = true) @Composable private fun ElderDetailHistoryPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder, {}, initialTab = 2) }
@Preview(name = "Elder Detail Training Status", showBackground = true) @Composable private fun ElderDetailTrainingPreview() = GraduationProjectTheme { ElderDetailScreen(previewElder, {}, initialTab = 3) }
