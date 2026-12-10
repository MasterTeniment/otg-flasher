package com.otgflashtool.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otgflashtool.app.protocol.HuaweiFastbootDeviceInfo
import com.otgflashtool.app.protocol.HuaweiHonorProtocol
import com.otgflashtool.app.protocol.HuaweiUpdatePartitionEntry
import com.otgflashtool.app.root.MultiFlashQueueItem
import com.otgflashtool.app.root.MultiFlashTargetMode
import com.otgflashtool.app.root.PostQueueRebootAction
import com.otgflashtool.app.root.QueueItemType
import com.otgflashtool.app.root.RootStatusInfo
import com.otgflashtool.app.tools.CustomRomRecoveryEngine
import com.otgflashtool.app.tools.DeviceProfileSource
import com.otgflashtool.app.tools.DeviceSpecProfile
import com.otgflashtool.app.tools.InAppBridgeAction
import com.otgflashtool.app.tools.OnlineAvailabilityResult
import com.otgflashtool.app.tools.RepairToolCategory
import com.otgflashtool.app.tools.RepairToolkitCatalog
import java.util.Locale

@Composable
fun RootAndToolkitTab(
    isFa: Boolean,
    isBusy: Boolean,
    // Root Opt-In state
    rootStatus: RootStatusInfo,
    onToggleRootOptIn: (Boolean) -> Unit,
    onProbeRootNow: () -> Unit,
    onResetHostUsbWithRoot: () -> Unit,
    onBackupHostPartitions: () -> Unit,
    // Multi-file Flashify Queue
    queueTargetMode: MultiFlashTargetMode,
    onQueueTargetModeChange: (MultiFlashTargetMode) -> Unit,
    queueItems: List<MultiFlashQueueItem>,
    onPickQueueFilesReplace: () -> Unit,
    onPickQueueFilesAppend: () -> Unit,
    onClearQueue: () -> Unit,
    onToggleQueueItem: (String, Boolean) -> Unit,
    onCycleQueueItemType: (String) -> Unit,
    onMoveQueueItem: (String, Int) -> Unit,
    onRemoveQueueItem: (String) -> Unit,
    queueBackupBeforeFlash: Boolean,
    onQueueBackupBeforeFlashChange: (Boolean) -> Unit,
    queueWipeCacheAfterZips: Boolean,
    onQueueWipeCacheChange: (Boolean) -> Unit,
    queuePostReboot: PostQueueRebootAction,
    onQueuePostRebootChange: (PostQueueRebootAction) -> Unit,
    targetAdbReady: Boolean,
    targetFastbootReady: Boolean,
    targetModeLabel: String,
    onExecuteQueueOnHostRoot: () -> Unit,
    onExecuteQueueOnTargetOtg: () -> Unit,
    // Smart Device Spec & Recovery / Custom ROM Finder
    hostSpecProfile: DeviceSpecProfile,
    usbTargetSpecProfile: DeviceSpecProfile?,
    onlineCheckResult: OnlineAvailabilityResult?,
    isCheckingOnlineAvail: Boolean,
    onCheckOnlineAvailability: (String) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    // Huawei & Honor
    huaweiFbInfo: HuaweiFastbootDeviceInfo?,
    huaweiUpdateEntries: List<HuaweiUpdatePartitionEntry>,
    huaweiUpdateFileName: String,
    onReadHuaweiFastbootInfo: () -> Unit,
    onSendHuaweiUnlockCode: (String, Boolean) -> Unit,
    onPickHuaweiUpdateApp: () -> Unit,
    onExtractHuaweiEntry: (HuaweiUpdatePartitionEntry) -> Unit,
    onSendHuaweiEntryToFastboot: (HuaweiUpdatePartitionEntry) -> Unit,
    onHuaweiAdbShortcut: (String) -> Unit,
    // Bridge back to main tabs
    onBridgeAction: (InAppBridgeAction) -> Unit,
    formatBytes: (Long) -> String
) {
    var subTab by remember { mutableIntStateOf(0) }
    var showHostQueueConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1) Opt-In Root Access Controller Card (Strictly OFF by default; never requests su on startup)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (rootStatus.isGranted) Color(0xFF10B981).copy(alpha = 0.65f)
                    else Color(0xFFF59E0B).copy(alpha = 0.45f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = if (rootStatus.isGranted) Color(0xFF34D399) else Color(0xFFFBBF24),
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (isFa) "دسترسی اختیاری روت (Root Opt-In)" else "Optional Root Access (Opt-In)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (isFa) {
                                    "در شروع برنامه هیچ درخواست روتی ارسال نمی‌شود؛ فقط در صورت نیاز اختیاری فعال کنید."
                                } else {
                                    "Never prompts for su on startup; enable optionally only when you need Root tools."
                                },
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8),
                                lineHeight = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = rootStatus.optInEnabled,
                        onCheckedChange = onToggleRootOptIn
                    )
                }

                if (rootStatus.optInEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        val statusLine = when {
                            rootStatus.isGranted -> {
                                val slotTxt = rootStatus.activeSlot.ifBlank { "A-only" }
                                "${rootStatus.suManager} (${rootStatus.suVersion}) ✅ · Slot=$slotTxt · SELinux=${rootStatus.selinuxMode}"
                            }
                            rootStatus.checked -> {
                                val err = rootStatus.errorDetail.ifBlank { if (isFa) "مجوز روت تایید نشد" else "Root denied" }
                                "⚠️ $err"
                            }
                            else -> if (isFa) {
                                "گزینه روت روشن است — برای بررسی Magisk/KernelSU دکمه زیر را بزنید."
                            } else {
                                "Opt-in enabled — tap the button below to verify su access."
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = statusLine,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (rootStatus.isGranted) Color(0xFF34D399) else Color(0xFFFCD34D)
                            )
                            if (rootStatus.isGranted) {
                                val parts = buildList {
                                    if (rootStatus.bootBlockPath.isNotBlank()) add("boot")
                                    if (rootStatus.initBootBlockPath.isNotBlank()) add("init_boot")
                                    if (rootStatus.recoveryBlockPath.isNotBlank()) add("recovery")
                                    if (rootStatus.vendorBootBlockPath.isNotBlank()) add("vendor_boot")
                                }.joinToString(", ")
                                Text(
                                    text = "Partitions: ${parts.ifBlank { "auto" }} · adbBin=${rootStatus.hostHasAdbBin} · fbBin=${rootStatus.hostHasFastbootBin}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Color(0xFF93C5FD)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onProbeRootNow,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isFa) "درخواست / تست روت (su)" else "Verify Root (su)",
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onResetHostUsbWithRoot,
                            enabled = !isBusy && rootStatus.isGranted,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Usb, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isFa) "رفع قفل USB OTG با روت" else "Root USB OTG Reset",
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2) Sub-section Navigation Bar inside Root Tab
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SubSectionButton(
                selected = subTab == 0,
                label = if (isFa) "صف چندگانه (Flashify)" else "Multi-Queue",
                onClick = { subTab = 0 },
                modifier = Modifier.weight(1f)
            )
            SubSectionButton(
                selected = subTab == 1,
                label = if (isFa) "ریکاوری و رام" else "Recovery & ROM",
                onClick = { subTab = 1 },
                modifier = Modifier.weight(1f)
            )
            SubSectionButton(
                selected = subTab == 2,
                label = if (isFa) "هواوی + باکس‌ها" else "Huawei & Tools",
                onClick = { subTab = 2 },
                modifier = Modifier.weight(1f)
            )
        }

        when (subTab) {
            0 -> FlashifyMultiQueueSection(
                isFa = isFa,
                isBusy = isBusy,
                rootStatus = rootStatus,
                queueTargetMode = queueTargetMode,
                onQueueTargetModeChange = onQueueTargetModeChange,
                queueItems = queueItems,
                onPickQueueFilesReplace = onPickQueueFilesReplace,
                onPickQueueFilesAppend = onPickQueueFilesAppend,
                onClearQueue = onClearQueue,
                onToggleQueueItem = onToggleQueueItem,
                onCycleQueueItemType = onCycleQueueItemType,
                onMoveQueueItem = onMoveQueueItem,
                onRemoveQueueItem = onRemoveQueueItem,
                queueBackupBeforeFlash = queueBackupBeforeFlash,
                onQueueBackupBeforeFlashChange = onQueueBackupBeforeFlashChange,
                queueWipeCacheAfterZips = queueWipeCacheAfterZips,
                onQueueWipeCacheChange = onQueueWipeCacheChange,
                queuePostReboot = queuePostReboot,
                onQueuePostRebootChange = onQueuePostRebootChange,
                targetAdbReady = targetAdbReady,
                targetFastbootReady = targetFastbootReady,
                targetModeLabel = targetModeLabel,
                onRequestHostFlashConfirm = { showHostQueueConfirm = true },
                onExecuteQueueOnTargetOtg = onExecuteQueueOnTargetOtg,
                onBackupHostPartitions = onBackupHostPartitions,
                formatBytes = formatBytes
            )

            1 -> RecoveryAndRomFinderSection(
                isFa = isFa,
                hostProfile = hostSpecProfile,
                usbTargetProfile = usbTargetSpecProfile,
                onlineCheckResult = onlineCheckResult,
                isCheckingOnline = isCheckingOnlineAvail,
                onCheckOnline = onCheckOnlineAvailability,
                onOpenExternalUrl = onOpenExternalUrl
            )

            else -> HuaweiAndToolkitSection(
                isFa = isFa,
                isBusy = isBusy,
                targetFastbootReady = targetFastbootReady,
                targetAdbReady = targetAdbReady,
                huaweiFbInfo = huaweiFbInfo,
                huaweiUpdateEntries = huaweiUpdateEntries,
                huaweiUpdateFileName = huaweiUpdateFileName,
                onReadHuaweiFastbootInfo = onReadHuaweiFastbootInfo,
                onSendHuaweiUnlockCode = onSendHuaweiUnlockCode,
                onPickHuaweiUpdateApp = onPickHuaweiUpdateApp,
                onExtractHuaweiEntry = onExtractHuaweiEntry,
                onSendHuaweiEntryToFastboot = onSendHuaweiEntryToFastboot,
                onHuaweiAdbShortcut = onHuaweiAdbShortcut,
                onBridgeAction = onBridgeAction,
                onOpenExternalUrl = onOpenExternalUrl,
                formatBytes = formatBytes
            )
        }
    }

    if (showHostQueueConfirm) {
        val enabledCount = queueItems.count { it.enabled }
        AlertDialog(
            onDismissRequest = { showHostQueueConfirm = false },
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(30.dp))
            },
            title = {
                Text(
                    text = if (isFa) "تایید فلش چندگانه روی این گوشی (Root)" else "Confirm Root Multi-Flash",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            },
            text = {
                Text(
                    text = if (isFa) {
                        "$enabledCount فایل انتخاب‌شده روی همین گوشی با دسترسی روت پردازش می‌شود:\n" +
                            "• فایل‌های .img مستقیم روی پارتیشن هدف (boot / recovery / init_boot / ...) رایت می‌شوند.\n" +
                            "• فایل‌های .zip به ترتیب داخل OpenRecoveryScript صف‌بندی می‌شوند.\n" +
                            "لطفاً مطمئن شوید فایل‌ها دقیقاً متعلق به همین مدل گوشی هستند."
                    } else {
                        "$enabledCount enabled items will be flashed to THIS rooted phone (.img via dd, .zip via OpenRecoveryScript). Ensure all files match your exact device model."
                    },
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHostQueueConfirm = false
                        onExecuteQueueOnHostRoot()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isFa) "شروع فلش با روت" else "Start Root Flash")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showHostQueueConfirm = false }) {
                    Text(if (isFa) "انصراف" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SubSectionButton(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun FlashifyMultiQueueSection(
    isFa: Boolean,
    isBusy: Boolean,
    rootStatus: RootStatusInfo,
    queueTargetMode: MultiFlashTargetMode,
    onQueueTargetModeChange: (MultiFlashTargetMode) -> Unit,
    queueItems: List<MultiFlashQueueItem>,
    onPickQueueFilesReplace: () -> Unit,
    onPickQueueFilesAppend: () -> Unit,
    onClearQueue: () -> Unit,
    onToggleQueueItem: (String, Boolean) -> Unit,
    onCycleQueueItemType: (String) -> Unit,
    onMoveQueueItem: (String, Int) -> Unit,
    onRemoveQueueItem: (String) -> Unit,
    queueBackupBeforeFlash: Boolean,
    onQueueBackupBeforeFlashChange: (Boolean) -> Unit,
    queueWipeCacheAfterZips: Boolean,
    onQueueWipeCacheChange: (Boolean) -> Unit,
    queuePostReboot: PostQueueRebootAction,
    onQueuePostRebootChange: (PostQueueRebootAction) -> Unit,
    targetAdbReady: Boolean,
    targetFastbootReady: Boolean,
    targetModeLabel: String,
    onRequestHostFlashConfirm: () -> Unit,
    onExecuteQueueOnTargetOtg: () -> Unit,
    onBackupHostPartitions: () -> Unit,
    formatBytes: (Long) -> String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF3B82F6).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isFa) {
                    "فلش چندگانه مثل Flashify + فلش ZIP روی گوشی دوم (OTG)"
                } else {
                    "Multi-File Flash Queue (Flashify Root + Target OTG)"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            Text(
                text = if (isFa) {
                    "چندین فایل .zip (رام، GApps، Magisk، کرنل) و .img (boot, recovery, init_boot, vendor_boot) را هم‌زمان انتخاب و ترتیب‌بندی کنید."
                } else {
                    "Select multiple .zip (ROM + GApps + Magisk) and .img files at once, reorder, backup & flash in sequence."
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                lineHeight = 16.sp
            )

            // Target Switch: Host Root vs Second Phone OTG
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val hostSel = queueTargetMode == MultiFlashTargetMode.HOST_ROOTED
                if (hostSel) {
                    Button(
                        onClick = { onQueueTargetModeChange(MultiFlashTargetMode.HOST_ROOTED) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isFa) "این گوشی (روت‌شده)" else "This Phone (Root)",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onQueueTargetModeChange(MultiFlashTargetMode.TARGET_OTG) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isFa) "گوشی دوم (OTG)" else "2nd Phone (OTG)",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { onQueueTargetModeChange(MultiFlashTargetMode.HOST_ROOTED) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isFa) "این گوشی (روت‌شده)" else "This Phone (Root)",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onQueueTargetModeChange(MultiFlashTargetMode.TARGET_OTG) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isFa) "گوشی دوم (OTG)" else "2nd Phone (OTG)",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (queueTargetMode == MultiFlashTargetMode.TARGET_OTG) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isFa) {
                            "وضعیت گوشی دوم: $targetModeLabel — پشتیبانی از صف چند ZIP در TWRP/OrangeFox/CWM و اندروید روت‌شده (su → OpenRecoveryScript) یا ایمیج‌های Fastboot."
                        } else {
                            "2nd Phone Status: $targetModeLabel — supports multi-ZIP in Custom Recovery OR rooted Android target (ADB su → OpenRecoveryScript) & Fastboot images."
                        },
                        fontSize = 11.sp,
                        color = if (targetAdbReady || targetFastbootReady) Color(0xFF34D399) else Color(0xFFFCA5A5),
                        lineHeight = 16.sp
                    )
                }
            }

            // Pick Multiple Files Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPickQueueFilesReplace,
                    enabled = !isBusy,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "انتخاب چندگانه فایل‌ها" else "Multi-Select Files",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onPickQueueFilesAppend,
                    enabled = !isBusy,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFa) "افزودن" else "Append",
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                if (queueItems.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearQueue,
                        enabled = !isBusy,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Queue Items List
            if (queueItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (isFa) {
                            "صف خالی است. با دکمه بالا می‌توانید هم‌زمان چندین فایل .zip و .img انتخاب کنید (در فایل‌منیجر انگشت را روی فایل اول نگه دارید و بقیه را تیک بزنید)."
                        } else {
                            "Queue is empty. Long-press in Android file picker to multi-select several .zip & .img files at once."
                        },
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 16.sp
                    )
                }
            } else {
                queueItems.forEachIndexed { idx, item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                if (item.enabled) Color(0xFF3B82F6).copy(alpha = 0.45f) else Color(0xFF1E293B),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.enabled,
                                    onCheckedChange = { onToggleQueueItem(item.id, it) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${idx + 1} · ${item.name}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatBytes(item.size),
                                        fontSize = 10.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveQueueItem(item.id, -1) },
                                    enabled = idx > 0 && !isBusy,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onMoveQueueItem(item.id, 1) },
                                    enabled = idx < queueItems.lastIndex && !isBusy,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onRemoveQueueItem(item.id) },
                                    enabled = !isBusy,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isFa) "نوع / پارتیشن هدف (برای تغییر لمس کنید):" else "Target type (tap to cycle):",
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8)
                                )
                                OutlinedButton(
                                    onClick = { onCycleQueueItemType(item.id) },
                                    enabled = !isBusy,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (isFa) item.type.labelFa else item.type.labelEn,
                                        fontSize = 10.sp,
                                        color = if (item.type.isZipPackage) Color(0xFF34D399) else Color(0xFF60A5FA),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = queueBackupBeforeFlash,
                    onCheckedChange = onQueueBackupBeforeFlashChange
                )
                Text(
                    text = if (isFa) "بکاپ خودکار boot / recovery قبل از فلش .img" else "Auto-backup boot/recovery before .img flash",
                    fontSize = 11.sp,
                    color = Color(0xFFE2E8F0)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = queueWipeCacheAfterZips,
                    onCheckedChange = onQueueWipeCacheChange
                )
                Text(
                    text = if (isFa) "پاک‌سازی Cache و Dalvik بعد از نصب ZIPها" else "Wipe Cache & Dalvik after ZIP queue",
                    fontSize = 11.sp,
                    color = Color(0xFFE2E8F0)
                )
            }

            Text(
                text = if (isFa) "عملیات پایان صف:" else "Post-queue action:",
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    PostQueueRebootAction.NONE to (if (isFa) "بدون ریبوت" else "No Reboot"),
                    PostQueueRebootAction.RECOVERY to (if (isFa) "ریبوت ریکاوری" else "Reboot Recovery"),
                    PostQueueRebootAction.SYSTEM to (if (isFa) "ریبوت سیستم" else "Reboot System"),
                    PostQueueRebootAction.BOOTLOADER to "Bootloader"
                ).forEach { (act, lbl) ->
                    val sel = queuePostReboot == act
                    if (sel) {
                        Button(
                            onClick = { onQueuePostRebootChange(act) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(lbl, fontSize = 11.sp, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onQueuePostRebootChange(act) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(lbl, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            // Execute Action Button
            val enabledCount = queueItems.count { it.enabled }
            if (queueTargetMode == MultiFlashTargetMode.HOST_ROOTED) {
                Button(
                    onClick = onRequestHostFlashConfirm,
                    enabled = !isBusy && rootStatus.isGranted && enabledCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "اجرای صف ($enabledCount فایل) روی این گوشی با روت" else "Flash Queue ($enabledCount) on Rooted Host",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onBackupHostPartitions,
                    enabled = !isBusy && rootStatus.isGranted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "بکاپ کامل boot / recovery / init_boot این گوشی با روت" else "Backup Host Boot / Recovery / Init_Boot",
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Button(
                    onClick = onExecuteQueueOnTargetOtg,
                    enabled = !isBusy && enabledCount > 0 && (targetAdbReady || targetFastbootReady),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "ارسال و فلش صف ($enabledCount فایل) روی گوشی دوم (OTG)" else "Flash Queue ($enabledCount) on 2nd Phone (OTG)",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RecoveryAndRomFinderSection(
    isFa: Boolean,
    hostProfile: DeviceSpecProfile,
    usbTargetProfile: DeviceSpecProfile?,
    onlineCheckResult: OnlineAvailabilityResult?,
    isCheckingOnline: Boolean,
    onCheckOnline: (String) -> Unit,
    onOpenExternalUrl: (String) -> Unit
) {
    var selectedSource by remember { mutableStateOf(DeviceProfileSource.HOST) }
    var manualQuery by remember { mutableStateOf("") }
    var selectedPresetCodename by remember { mutableStateOf<String?>(null) }

    val activeProfile = when (selectedSource) {
        DeviceProfileSource.HOST -> hostProfile
        DeviceProfileSource.USB_TARGET -> usbTargetProfile ?: hostProfile
        DeviceProfileSource.MANUAL -> {
            val preset = selectedPresetCodename?.let { code ->
                CustomRomRecoveryEngine.KNOWN_DEVICES.firstOrNull { it.codename == code }
            }
            if (preset != null) CustomRomRecoveryEngine.fromPreset(preset)
            else CustomRomRecoveryEngine.buildCustomManualProfile(manualQuery)
        }
    }

    val recoveries = remember(activeProfile) { CustomRomRecoveryEngine.recommendRecoveries(activeProfile) }
    val roms = remember(activeProfile) { CustomRomRecoveryEngine.recommendCustomRoms(activeProfile) }
    val matchingPresets = remember(manualQuery) { CustomRomRecoveryEngine.searchDevices(manualQuery) }

    // Card 1: Custom Recoveries Showcase + "برای کدام موبایل میخوای؟" right below!
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isFa) "بخش ریکاوری‌های کاستوم (TWRP · OrangeFox · PBRP · SHRP)" else "Custom Recoveries (TWRP · OrangeFox · PBRP · SHRP)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            Text(
                text = if (isFa) {
                    "بهترین کاستوم ریکاوری و کاستوم رام بر اساس مشخصات سخت‌افزاری، کدنام، معماری ۳۲/۶۴ بیت و پارتیشن‌بندی گوشی انتخاب‌شده:"
                } else {
                    "Smart Custom Recovery & ROM finder matched to device codename, 32/64-bit ABI, RAM & partition layout:"
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                lineHeight = 16.sp
            )

            // Prominent "برای کدام موبایل می‌خواهی؟" Selector
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF3B82F6).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isFa) "برای کدام موبایل می‌خواهی؟" else "Which mobile phone do you want it for?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF60A5FA)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SubSectionButton(
                            selected = selectedSource == DeviceProfileSource.HOST,
                            label = if (isFa) "همین گوشی" else "Host",
                            onClick = { selectedSource = DeviceProfileSource.HOST },
                            modifier = Modifier.weight(1f)
                        )
                        SubSectionButton(
                            selected = selectedSource == DeviceProfileSource.USB_TARGET,
                            label = if (isFa) "گوشی OTG" else "USB Target",
                            onClick = { selectedSource = DeviceProfileSource.USB_TARGET },
                            modifier = Modifier.weight(1f)
                        )
                        SubSectionButton(
                            selected = selectedSource == DeviceProfileSource.MANUAL,
                            label = if (isFa) "جستجوی مدل" else "Search Model",
                            onClick = { selectedSource = DeviceProfileSource.MANUAL },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (selectedSource == DeviceProfileSource.USB_TARGET && usbTargetProfile == null) {
                        Text(
                            text = if (isFa) {
                                "گوشی دومی در حالت ADB/Fastboot/AT متصل نیست؛ فعلاً مشخصات این گوشی مبدا نمایش داده می‌شود."
                            } else {
                                "No USB target connected in ADB/Fastboot/AT yet; showing Host specs."
                            },
                            fontSize = 10.sp,
                            color = Color(0xFFFCD34D)
                        )
                    }

                    if (selectedSource == DeviceProfileSource.MANUAL) {
                        OutlinedTextField(
                            value = manualQuery,
                            onValueChange = {
                                manualQuery = it
                                selectedPresetCodename = null
                            },
                            label = {
                                Text(
                                    if (isFa) "مدل یا کدنام گوشی را بنویسید (مثلاً a13ve, SM-A137F, vayu, Poco X3)" else "Model or codename (e.g. vayu, a13ve, SM-A528B)",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            textStyle = TextStyle(textDirection = TextDirection.Ltr),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            matchingPresets.take(10).forEach { preset ->
                                val isSel = selectedPresetCodename == preset.codename
                                if (isSel) {
                                    Button(
                                        onClick = { selectedPresetCodename = preset.codename },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("${preset.model} (${preset.codename})", fontSize = 10.sp, maxLines = 1)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            selectedPresetCodename = preset.codename
                                            manualQuery = preset.codename
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("${preset.model} (${preset.codename})", fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // Active Spec Readout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020617), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${activeProfile.brand} ${activeProfile.model} · codename=${activeProfile.codename} · " +
                                "${if (activeProfile.is64Bit) "64-bit" else "32-bit ART"} · RAM=${String.format(Locale.US, "%.1f", activeProfile.ramGb)}GB · " +
                                "${activeProfile.partitionLayoutHint}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF93C5FD),
                            lineHeight = 14.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { onCheckOnline(activeProfile.codename) },
                        enabled = !isCheckingOnline && activeProfile.codename.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCheckingOnline) {
                                if (isFa) "در حال استعلام آنلاین سرورهای TWRP/OrangeFox/Lineage..." else "Checking official servers..."
                            } else {
                                if (isFa) "بررسی آنلاین نسخه رسمی برای ${activeProfile.codename}" else "Check Official Builds Online (${activeProfile.codename})"
                            },
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (onlineCheckResult != null && onlineCheckResult.codename.equals(activeProfile.codename, ignoreCase = true)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF064E3B).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("TWRP: ${onlineCheckResult.twrpOfficial}", fontSize = 10.sp, color = Color(0xFFA7F3D0))
                                Text("OrangeFox: ${onlineCheckResult.orangeFoxOfficial}", fontSize = 10.sp, color = Color(0xFFA7F3D0))
                                Text("LineageOS: ${onlineCheckResult.lineageOfficial}", fontSize = 10.sp, color = Color(0xFFA7F3D0))
                                Text("crDroid: ${onlineCheckResult.crDroidOfficial}", fontSize = 10.sp, color = Color(0xFFA7F3D0))
                            }
                        }
                    }
                }
            }

            // Custom Recovery Cards
            recoveries.forEach { rec ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rec.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${rec.recommendedScore}%",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF34D399)
                            )
                        }
                        Text(
                            text = if (isFa) rec.badgeFa else rec.badgeEn,
                            fontSize = 10.sp,
                            color = Color(0xFF60A5FA),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isFa) rec.summaryFa else rec.summaryEn,
                            fontSize = 11.sp,
                            color = Color(0xFFCBD5E1),
                            lineHeight = 16.sp
                        )
                        Text(
                            text = if (isFa) "پارتیشن فلش: ${rec.flashPartitionHint}" else "Flash target: ${rec.flashPartitionHint}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFBBF24)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenExternalUrl(rec.officialDeviceUrl) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFa) "صفحه رسمی" else "Official", fontSize = 10.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onOpenExternalUrl(rec.searchUrl) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFa) "جستجو در XDA" else "Search XDA", fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    // Card 2: Best Custom ROMs Ranked for Selected Phone
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isFa) {
                    "پیشنهاد بهترین کاستوم رام‌ها برای ${activeProfile.model} (${activeProfile.codename})"
                } else {
                    "Best Custom ROMs for ${activeProfile.model} (${activeProfile.codename})"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            roms.forEach { rom ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rom.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${rom.score}%",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFFC084FC)
                            )
                        }
                        Text(
                            text = if (isFa) rom.matchTierFa else rom.matchTierEn,
                            fontSize = 10.sp,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isFa) rom.reasonFa else rom.reasonEn,
                            fontSize = 11.sp,
                            color = Color(0xFFCBD5E1),
                            lineHeight = 16.sp
                        )
                        Text(
                            text = if (isFa) "روش نصب: ${rom.flashMethodFa}" else "Flash via: ${rom.flashMethodEn}",
                            fontSize = 10.sp,
                            color = Color(0xFF93C5FD)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenExternalUrl(rom.officialUrl) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFa) "دانلود رسمی" else "Official", fontSize = 10.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onOpenExternalUrl(rom.xdaSearchUrl) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFa) "انجمن XDA" else "XDA Thread", fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HuaweiAndToolkitSection(
    isFa: Boolean,
    isBusy: Boolean,
    targetFastbootReady: Boolean,
    targetAdbReady: Boolean,
    huaweiFbInfo: HuaweiFastbootDeviceInfo?,
    huaweiUpdateEntries: List<HuaweiUpdatePartitionEntry>,
    huaweiUpdateFileName: String,
    onReadHuaweiFastbootInfo: () -> Unit,
    onSendHuaweiUnlockCode: (String, Boolean) -> Unit,
    onPickHuaweiUpdateApp: () -> Unit,
    onExtractHuaweiEntry: (HuaweiUpdatePartitionEntry) -> Unit,
    onSendHuaweiEntryToFastboot: (HuaweiUpdatePartitionEntry) -> Unit,
    onHuaweiAdbShortcut: (String) -> Unit,
    onBridgeAction: (InAppBridgeAction) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    formatBytes: (Long) -> String
) {
    var unlockCodeInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(RepairToolCategory.ALL) }
    var toolkitSearch by remember { mutableStateOf("") }

    // 1) Huawei & Honor Dedicated Card
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(20.dp))
                Text(
                    text = if (isFa) "ماژول تخصصی هواوی و آنر (Huawei / Honor)" else "Huawei & Honor Service Module",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
            Text(
                text = if (isFa) {
                    "خواندن اطلاعات EMUI/MagicOS، پارتیشن‌های ویژه (recovery_ramdisk / erecovery_ramdisk / kernel / ramdisk)، آنلاک با کد ۱۶ رقمی، ریبوت eRecovery و استخراج/تحلیل پکیج UPDATE.APP."
                } else {
                    "Read EMUI/MagicOS bootloader info, manage recovery_ramdisk/kernel/ramdisk, unlock with 16-digit code, reboot eRecovery & parse/extract UPDATE.APP."
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                lineHeight = 16.sp
            )

            if (huaweiFbInfo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF020617), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = huaweiFbInfo.rawLines.joinToString("\n"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color(0xFFFCA5A5),
                        lineHeight = 15.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onReadHuaweiFastbootInfo,
                    enabled = !isBusy && targetFastbootReady,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isFa) "خواندن Huawei Fastboot" else "Read Huawei Fastboot",
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { onHuaweiAdbShortcut("erecover") },
                    enabled = !isBusy && targetAdbReady,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isFa) "ورود به eRecovery" else "Reboot eRecovery",
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedTextField(
                value = unlockCodeInput,
                onValueChange = { unlockCodeInput = it },
                label = {
                    Text(
                        if (isFa) "کد آنلاک بوت‌لودر هواوی (۱۶ کاراکتر) — اختیاری" else "Huawei Bootloader Unlock Code (optional)",
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                },
                textStyle = TextStyle(textDirection = TextDirection.Ltr),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSendHuaweiUnlockCode(unlockCodeInput, false) },
                    enabled = !isBusy && targetFastbootReady && unlockCodeInput.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("oem unlock", fontSize = 11.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onSendHuaweiUnlockCode(unlockCodeInput, true) },
                    enabled = !isBusy && targetFastbootReady && unlockCodeInput.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("oem relock", fontSize = 11.sp, maxLines = 1)
                }
            }

            HorizontalDivider(color = Color(0xFF1F2937))

            Text(
                text = if (isFa) "اسکنر و استخراج پارتیشن از فایل UPDATE.APP" else "Huawei UPDATE.APP Partition Scanner & Extractor",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color(0xFFFCA5A5)
            )
            OutlinedButton(
                onClick = onPickHuaweiUpdateApp,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = huaweiUpdateFileName.ifBlank {
                        if (isFa) "انتخاب فایل UPDATE.APP هواوی / آنر" else "Pick Huawei UPDATE.APP"
                    },
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (huaweiUpdateEntries.isNotEmpty()) {
                Text(
                    text = if (isFa) "${huaweiUpdateEntries.size} پارتیشن داخل UPDATE.APP یافت شد:" else "${huaweiUpdateEntries.size} modules found inside UPDATE.APP:",
                    fontSize = 11.sp,
                    color = Color(0xFF34D399)
                )
                huaweiUpdateEntries.take(30).forEach { entry ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.name} → ${entry.fastbootPartitionHint}",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "${formatBytes(entry.dataSize)} · ${entry.date.ifBlank { entry.hardwareId }}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onExtractHuaweiEntry(entry) },
                                    enabled = !isBusy,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(if (isFa) "استخراج .img" else "Extract", fontSize = 10.sp)
                                }
                                if (targetFastbootReady) {
                                    Button(
                                        onClick = { onSendHuaweiEntryToFastboot(entry) },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(if (isFa) "فلش" else "Flash", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 2) Comprehensive Mobile Repair Tools, Boxes & Dongles Hub
    val filteredTools = remember(selectedCategory, toolkitSearch) {
        RepairToolkitCatalog.filterTools(selectedCategory, toolkitSearch)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF22D3EE), modifier = Modifier.size(20.dp))
                Text(
                    text = if (isFa) "دستیار جامع باکس‌ها، دانگل‌ها و ابزارهای تعمیراتی دنیا" else "Global Repair Boxes, Dongles & Free Tools Hub",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
            Text(
                text = if (isFa) {
                    "بهره‌گیری یکپارچه از منطق و گردش‌کار تمام ابزارهای رایگان و حرفه‌ای (Chimera, UnlockTool, Z3X, Octoplus, Hydra, UMT, EFT, Pandora, Infinity CM2, HCU, Odin, Mi Flash, SP Flash, QFIL, EasyJTAG, Borneo و...) همراه با اجرای معادل OTG داخل همین برنامه."
                } else {
                    "Unified directory & OTG workflow bridges across Chimera, UnlockTool, Z3X, Octoplus, Hydra, UMT, EFT, Pandora, CM2, HCU, Odin, SP Flash, QFIL, EasyJTAG & more."
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                lineHeight = 16.sp
            )

            OutlinedTextField(
                value = toolkitSearch,
                onValueChange = { toolkitSearch = it },
                label = { Text(if (isFa) "جستجوی باکس، ابزار یا برند (مثل Chimera, Huawei, MTK, QFIL)" else "Search box, tool or brand", fontSize = 11.sp, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RepairToolCategory.values().forEach { cat ->
                    val sel = selectedCategory == cat
                    val lbl = if (isFa) cat.labelFa else cat.labelEn
                    if (sel) {
                        Button(
                            onClick = { selectedCategory = cat },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(lbl, fontSize = 10.sp, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selectedCategory = cat },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(lbl, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }

            filteredTools.forEach { tool ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tool.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (tool.isFree) (if (isFa) "رایگان" else "FREE") else (if (isFa) "تخصصی/پولی" else "PRO"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (tool.isFree) Color(0xFF34D399) else Color(0xFFFBBF24)
                            )
                        }
                        Text(
                            text = "${tool.supportedScope} · ${if (isFa) tool.licenseNoteFa else tool.licenseNoteEn}",
                            fontSize = 10.sp,
                            color = Color(0xFF60A5FA)
                        )
                        Text(
                            text = if (isFa) tool.descFa else tool.descEn,
                            fontSize = 11.sp,
                            color = Color(0xFFCBD5E1),
                            lineHeight = 16.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (tool.bridgeAction != null) {
                                Button(
                                    onClick = { onBridgeAction(tool.bridgeAction) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1.3f).height(32.dp)
                                ) {
                                    Text(
                                        text = if (isFa) tool.bridgeLabelFa else tool.bridgeLabelEn,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { onOpenExternalUrl(tool.officialUrl) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(0.7f).height(32.dp)
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFa) "سایت رسمی" else "Website", fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
