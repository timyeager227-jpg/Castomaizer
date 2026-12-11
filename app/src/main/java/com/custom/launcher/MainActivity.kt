package com.custom.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.launcher.theme.BuiltInThemes
import com.custom.launcher.theme.FontStylePreset
import com.custom.launcher.theme.InstalledAppItem
import com.custom.launcher.theme.LauncherTheme
import com.custom.launcher.theme.ThemePackManager
import com.custom.launcher.ui.effects.SnowOverlay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = ThemePackManager(this)
        val apps = manager.loadInstalledApps()

        setContent {
            LauncherScreen(
                manager = manager,
                apps = apps,
                onOpenHomeSettings = {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LauncherScreen(
    manager: ThemePackManager,
    apps: List<InstalledAppItem>,
    onOpenHomeSettings: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var activeTheme by remember { mutableStateOf(BuiltInThemes.winterSnowTheme) }
    var snowEnabled by remember { mutableStateOf(activeTheme.snowEffectEnabled) }
    var showCustomizerSheet by remember { mutableStateOf(false) }
    var styleQuery by remember { mutableStateOf("Зимний новогодний стиль, падающий снег, тёплое золото и лёд") }
    var jsonImportInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val customWallpaperBitmap = remember(activeTheme.wallpaperBitmapBase64) {
        activeTheme.wallpaperBitmapBase64?.let { manager.decodeBase64Bitmap(it) }
    }

    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            if (customWallpaperBitmap != null) {
                Image(
                    bitmap = customWallpaperBitmap.asImageBitmap(),
                    contentDescription = "Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0D1B2A),
                                    activeTheme.iconBadgeColor.copy(alpha = 0.85f),
                                    Color(0xFF070B12)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTheme.name,
                            color = activeTheme.labelColor,
                            fontFamily = activeTheme.fontPreset.fontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Шрифт: ${activeTheme.fontPreset.displayName}",
                            color = activeTheme.labelColor.copy(alpha = 0.8f),
                            fontFamily = activeTheme.fontPreset.fontFamily,
                            fontSize = 12.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenHomeSettings) {
                            Text("Лаунчер", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showCustomizerSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = activeTheme.accentColor)
                        ) {
                            Text("Стили и эффекты", color = Color.Black, fontSize = 12.sp)
                        }
                    }
                }

                statusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = msg,
                        color = activeTheme.accentColor,
                        fontFamily = activeTheme.fontPreset.fontFamily,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        val overrideBitmap = activeTheme.iconOverridesBase64[app.packageName]
                            ?.let { manager.decodeBase64Bitmap(it) }
                        val displayBitmap = overrideBitmap ?: app.defaultIcon

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val launchIntent = context.packageManager
                                        .getLaunchIntentForPackage(app.packageName)
                                    if (launchIntent != null) {
                                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(launchIntent)
                                    }
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(activeTheme.iconBadgeColor)
                                    .padding(8.dp)
                            ) {
                                Image(
                                    bitmap = displayBitmap.asImageBitmap(),
                                    contentDescription = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = app.label,
                                color = activeTheme.labelColor,
                                fontFamily = activeTheme.fontPreset.fontFamily,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            SnowOverlay(enabled = snowEnabled)

            if (showCustomizerSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showCustomizerSheet = false }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Настройка стиля и эффектов",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Падающий снег на экране")
                            Switch(
                                checked = snowEnabled,
                                onCheckedChange = { snowEnabled = it }
                            )
                        }

                        Text("Готовые стили:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BuiltInThemes.all.forEach { preset ->
                                OutlinedButton(
                                    onClick = {
                                        activeTheme = preset
                                        snowEnabled = preset.snowEffectEnabled
                                        statusMessage = "Применён стиль: ${preset.name}"
                                    }
                                ) {
                                    Text(preset.name, fontSize = 11.sp)
                                }
                            }
                        }

                        Text("Шрифт рабочего стола:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FontStylePreset.entries.forEach { font ->
                                OutlinedButton(
                                    onClick = {
                                        activeTheme = activeTheme.copy(fontPreset = font)
                                        statusMessage = "Выбран шрифт: ${font.displayName}"
                                    }
                                ) {
                                    Text(font.name, fontSize = 10.sp)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = styleQuery,
                            onValueChange = { styleQuery = it },
                            label = { Text("Описание стиля для Nano Banana 3") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val prompt = manager.buildNanoBananaPrompt(styleQuery)
                                    clipboard.setText(AnnotatedString(prompt))
                                    statusMessage = "Промпт для Nano Banana 3 скопирован в буфер"
                                }
                            ) {
                                Text("Копировать промпт")
                            }

                            customWallpaperBitmap?.let { bmp ->
                                OutlinedButton(
                                    onClick = {
                                        val ok = manager.applySystemWallpaper(bmp)
                                        statusMessage = if (ok) {
                                            "Обои темы применены к системе"
                                        } else {
                                            "Не удалось обновить системные обои"
                                        }
                                    }
                                ) {
                                    Text("Обои в систему")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = jsonImportInput,
                            onValueChange = { jsonImportInput = it },
                            label = { Text("JSON-пакет темы (иконки, обои, шрифт)") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                manager.parseThemeJson(jsonImportInput)
                                    .onSuccess { parsed ->
                                        activeTheme = parsed
                                        snowEnabled = parsed.snowEffectEnabled
                                        statusMessage = "Установлен пакет стиля: ${parsed.name}"
                                        showCustomizerSheet = false
                                    }
                                    .onFailure { err ->
                                        statusMessage = "Ошибка JSON: ${err.message}"
                                    }
                            }
                        ) {
                            Text("Установить стиль из JSON")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
