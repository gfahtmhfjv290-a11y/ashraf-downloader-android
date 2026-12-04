package com.ashraf.downloader.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashraf.downloader.engine.DownloadFormat
import com.ashraf.downloader.engine.VideoQuality

private val BgNavy = Color(0xFF0A1128)
private val BgBar = Color(0xFF0C1532)
private val BgCard = Color(0xFF101B3B)
private val BgInput = Color(0xFF0E1836)
private val BorderBlue = Color(0xFF213468)
private val GoldAccent = Color(0xFFFACC15)
private val CyanStart = Color(0xFF22D3EE)
private val BlueEnd = Color(0xFF007BFF)
private val TextMuted = Color(0xFFA0AEC0)

@Composable
fun AshrafDownloaderApp() {
    var isArabic by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var urlText by remember { mutableStateOf("") }
    var selectedQuality by remember { mutableStateOf(VideoQuality.Q_1080P) }
    var selectedFormat by remember { mutableStateOf(DownloadFormat.MP4) }
    var qualityExpanded by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            containerColor = BgNavy,
            topBar = {
                TopHeaderBar(
                    isArabic = isArabic,
                    onToggleLanguage = { isArabic = !isArabic }
                )
            },
            bottomBar = {
                BottomNavBar(
                    isArabic = isArabic,
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (selectedTab == 0) {
                    // البطاقة الرئيسية المطابقة للصورة
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(BgCard)
                            .border(1.dp, BorderBlue, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic)
                                        "أشرف لتنزيل الفيديوهات والموسيقى"
                                    else
                                        "Ashraf Video & Music Downloader",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 30.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isArabic)
                                        "تنزيل سريع ومجاني من جميع مواقع التواصل الاجتماعي بجودة عالية حتى 1080p و 4K أو بصيغة MP3."
                                    else
                                        "Fast & free downloads from all social media platforms up to 1080p, 4K, or MP3.",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            // مكان شعار التطبيق الدائري
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(CyanStart, BlueEnd)))
                                    .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = "Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // حقل إدخال الرابط مع زر لصق
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgInput)
                                .border(1.dp, BorderBlue, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = CyanStart
                            )
                            TextField(
                                value = urlText,
                                onValueChange = { urlText = it },
                                placeholder = {
                                    Text(
                                        text = if (isArabic) "أدخل رابط الفيديو هنا..." else "Paste video link here...",
                                        color = TextMuted,
                                        fontSize = 14.sp
                                    )
                                },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    clipboard.getText()?.text?.let { urlText = it }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A2C5B)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentPaste,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "لصق" else "Paste",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // زر استخراج الرابط المباشر
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            OutlinedButton(
                                onClick = { /* استدعاء DownloadEngine.extractInfo(urlText) */ },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderBlue),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = BgInput)
                            ) {
                                Text(
                                    text = if (isArabic) "استخراج الرابط المباشر" else "Extract Direct Link",
                                    color = Color(0xFF8AB4F8),
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // قسم جودة التحميل
                        Text(
                            text = if (isArabic) "جودة التحميل" else "Download Quality",
                            color = TextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BgInput)
                                    .border(1.dp, BorderBlue, RoundedCornerShape(12.dp))
                                    .clickable { qualityExpanded = true }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) selectedQuality.labelAr else selectedQuality.labelEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }

                            DropdownMenu(
                                expanded = qualityExpanded,
                                onDismissRequest = { qualityExpanded = false },
                                modifier = Modifier.background(BgCard)
                            ) {
                                VideoQuality.entries.forEach { quality ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (isArabic) quality.labelAr else quality.labelEn,
                                                color = Color.White
                                            )
                                        },
                                        onClick = {
                                            selectedQuality = quality
                                            qualityExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // أزرار اختيار MP4 / MP3
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FormatCard(
                                title = "MP3",
                                subtitle = if (isArabic) "صوت فقط" else "Audio Only",
                                icon = Icons.Outlined.MusicNote,
                                selected = selectedFormat == DownloadFormat.MP3,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedFormat = DownloadFormat.MP3 }
                            )
                            FormatCard(
                                title = "MP4",
                                subtitle = if (isArabic) "فيديو مع الصوت" else "Video + Audio",
                                icon = Icons.Outlined.Videocam,
                                selected = selectedFormat == DownloadFormat.MP4,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedFormat = DownloadFormat.MP4 }
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // تحسين v4.2: زر بدء التنزيل المباشر
                        Button(
                            onClick = { /* بدء DownloadForegroundService */ },
                            enabled = urlText.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(CyanStart, BlueEnd))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) "تنزيل الآن (v4.2)" else "Download Now (v4.2)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(isArabic: Boolean, onToggleLanguage: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgBar)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CyanStart, BlueEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("ASHRAF DOWNLOADER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("v4.2", color = CyanStart, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        OutlinedButton(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderBlue),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF132046)),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (isArabic) "English" else "العربية",
                color = GoldAccent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun FormatCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundModifier = if (selected) {
        Modifier.background(Brush.horizontalGradient(listOf(CyanStart, BlueEnd)))
    } else {
        Modifier
            .background(BgInput)
            .border(1.dp, BorderBlue, RoundedCornerShape(14.dp))
    }

    Row(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .then(backgroundModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                subtitle,
                color = if (selected) Color.White.copy(alpha = 0.9f) else TextMuted,
                fontSize = 12.sp
            )
        }
        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun BottomNavBar(isArabic: Boolean, selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val items = listOf(
        Pair(if (isArabic) "الرئيسية" else "Home", Icons.Outlined.Home),
        Pair(if (isArabic) "المحملات" else "Downloads", Icons.Outlined.Folder),
        Pair(if (isArabic) "المفضلة" else "Favorites", Icons.Outlined.StarOutline),
        Pair(if (isArabic) "حول التطبيق" else "About", Icons.Outlined.Info),
        Pair(if (isArabic) "الإعدادات" else "Settings", Icons.Outlined.Settings)
    )

    NavigationBar(
        containerColor = BgBar,
        modifier = Modifier.border(width = 0.5.dp, color = BorderBlue)
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedTab == index
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(index) },
                icon = {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.first,
                        tint = if (selected) GoldAccent else TextMuted
                    )
                },
                label = {
                    Text(
                        text = item.first,
                        color = if (selected) GoldAccent else TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
            )
        }
    }
}
