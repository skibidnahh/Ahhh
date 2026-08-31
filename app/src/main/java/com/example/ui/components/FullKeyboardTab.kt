package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bluetooth.HidKeyCodes
import com.example.ui.viewmodel.SenderUiState
import com.example.ui.viewmodel.SenderViewModel

@Composable
fun FullKeyboardTab(
    uiState: SenderUiState,
    viewModel: SenderViewModel,
    modifier: Modifier = Modifier
) {
    var showFunctionKeys by remember { mutableStateOf(false) }
    var showNavigationKeys by remember { mutableStateOf(false) }
    var showSymbolsGrid by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Text Input & Quick Send Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Gõ chuỗi văn bản gửi trực tiếp",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.textToSend,
                        onValueChange = { viewModel.setTextToSend(it) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("full_keyboard_input"),
                        placeholder = { Text("Nhập chữ, số hoặc ký tự bất kỳ...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            viewModel.sendCustomString(uiState.textToSend, uiState.appendEnter)
                        }),
                        trailingIcon = {
                            if (uiState.textToSend.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setTextToSend("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Xóa")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = { viewModel.sendCustomString(uiState.textToSend, false) },
                        enabled = uiState.textToSend.isNotEmpty(),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("send_text_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Gửi")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gửi", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mã phím cuối: ${uiState.lastSentKeyCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace
                    )

                    FilledTonalButton(
                        onClick = { viewModel.sendCustomString(uiState.textToSend, true) },
                        enabled = uiState.textToSend.isNotEmpty(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Gửi + Enter ↵", fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. Active Modifier Toggles Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModifierToggleButton(
                label = "Shift ⇧",
                isActive = uiState.isShiftActive,
                onClick = { viewModel.toggleShift() },
                testTag = "shift_modifier_toggle"
            )
            ModifierToggleButton(
                label = "Ctrl ⌃",
                isActive = uiState.isCtrlActive,
                onClick = { viewModel.toggleCtrl() },
                testTag = "ctrl_modifier_toggle"
            )
            ModifierToggleButton(
                label = "Alt ⌥",
                isActive = uiState.isAltActive,
                onClick = { viewModel.toggleAlt() },
                testTag = "alt_modifier_toggle"
            )
            ModifierToggleButton(
                label = "Win ⌘",
                isActive = uiState.isGuiActive,
                onClick = { viewModel.toggleGui() },
                testTag = "gui_modifier_toggle"
            )
            KeyButton(
                label = "Esc",
                subLabel = "0x29",
                onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_ESCAPE, "Esc") },
                modifier = Modifier.width(64.dp)
            )
            KeyButton(
                label = "Tab",
                subLabel = "0x2B",
                onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_TAB, "Tab") },
                modifier = Modifier.width(64.dp)
            )
        }

        // 3. Main Keyboard Surface (Numbers & QWERTY layout)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: Numbers & Shift symbols (1! 2@ 3# 4$ 5% 6^ 7& 8* 9( 0) -_ =+)
                val numberPairs = listOf(
                    Pair('1', '!'), Pair('2', '@'), Pair('3', '#'), Pair('4', '$'),
                    Pair('5', '%'), Pair('6', '^'), Pair('7', '&'), Pair('8', '*'),
                    Pair('9', '('), Pair('0', ')'), Pair('-', '_'), Pair('=', '+')
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    numberPairs.forEach { (main, shift) ->
                        val displayChar = if (uiState.isShiftActive) shift else main
                        DualCharKey(
                            topChar = shift,
                            bottomChar = main,
                            isShifted = uiState.isShiftActive,
                            onClick = { viewModel.sendCharKey(displayChar) }
                        )
                    }
                    KeyButton(
                        label = "⌫",
                        subLabel = "Del",
                        onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_BACKSPACE, "Backspace") },
                        modifier = Modifier.width(54.dp),
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    )
                }

                // Row 2: Q W E R T Y U I O P [ { ] } \ |
                val qwertyRow1 = listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P', '[', ']', '\\')
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    qwertyRow1.forEach { char ->
                        val effectiveChar = if (uiState.isShiftActive) char.uppercaseChar() else char.lowercaseChar()
                        SingleCharKey(
                            char = effectiveChar,
                            onClick = { viewModel.sendCharKey(effectiveChar) }
                        )
                    }
                }

                // Row 3: A S D F G H J K L ; : ' "
                val qwertyRow2 = listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', ';', '\'')
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    qwertyRow2.forEach { char ->
                        val effectiveChar = if (uiState.isShiftActive) char.uppercaseChar() else char.lowercaseChar()
                        SingleCharKey(
                            char = effectiveChar,
                            onClick = { viewModel.sendCharKey(effectiveChar) }
                        )
                    }
                }

                // Row 4: Shift, Z X C V B N M , < . > / ?
                val qwertyRow3 = listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M', ',', '.', '/')
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModifierToggleButton(
                        label = "⇧",
                        isActive = uiState.isShiftActive,
                        onClick = { viewModel.toggleShift() },
                        modifier = Modifier.width(48.dp)
                    )
                    qwertyRow3.forEach { char ->
                        val effectiveChar = if (uiState.isShiftActive) {
                            when (char) {
                                ',' -> '<'
                                '.' -> '>'
                                '/' -> '?'
                                else -> char.uppercaseChar()
                            }
                        } else {
                            char.lowercaseChar()
                        }
                        SingleCharKey(
                            char = effectiveChar,
                            onClick = { viewModel.sendCharKey(effectiveChar) }
                        )
                    }
                    KeyButton(
                        label = "↵ Enter",
                        subLabel = "0x28",
                        onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_ENTER, "Enter") },
                        modifier = Modifier.width(72.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }

                // Row 5: Space, Backspace, Clear, Del
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyButton(
                        label = "Space",
                        icon = Icons.Default.SpaceBar,
                        onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_SPACE, "Space") },
                        modifier = Modifier.weight(1.8f)
                    )
                    KeyButton(
                        label = "Delete",
                        subLabel = "0x4C",
                        onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_DELETE, "Delete") },
                        modifier = Modifier.weight(1f)
                    )
                    KeyButton(
                        label = "Caps",
                        subLabel = "0x39",
                        onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_CAPS_LOCK, "Caps Lock") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Quick Navigation Keys Panel (Collapsible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNavigationKeys = !showNavigationKeys },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Phím Điều Hướng & Di Chuyển (Arrows, Home, End)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (showNavigationKeys) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                AnimatedVisibility(visible = showNavigationKeys) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            KeyButton(label = "Home", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_HOME, "Home") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "↑ Lên", icon = Icons.Default.ArrowUpward, onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_UP_ARROW, "Up") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "PgUp", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_PAGE_UP, "PgUp") }, modifier = Modifier.width(72.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            KeyButton(label = "← Trái", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_LEFT_ARROW, "Left") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "↓ Xuống", icon = Icons.Default.ArrowDownward, onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_DOWN_ARROW, "Down") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "Phải →", icon = Icons.Default.ArrowForward, onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_RIGHT_ARROW, "Right") }, modifier = Modifier.width(72.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            KeyButton(label = "End", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_END, "End") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "Insert", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_INSERT, "Insert") }, modifier = Modifier.width(72.dp))
                            KeyButton(label = "PgDn", onClick = { viewModel.sendSingleKeyCode(HidKeyCodes.KEY_PAGE_DOWN, "PgDn") }, modifier = Modifier.width(72.dp))
                        }
                    }
                }
            }
        }

        // 5. Function Keys Panel F1 - F12 (Collapsible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showFunctionKeys = !showFunctionKeys },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hàng Phím Chức Năng (F1 - F12)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (showFunctionKeys) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                AnimatedVisibility(visible = showFunctionKeys) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 1..6) {
                                val code = (HidKeyCodes.KEY_F1 + i - 1).toByte()
                                KeyButton(
                                    label = "F$i",
                                    onClick = { viewModel.sendSingleKeyCode(code, "F$i") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 7..12) {
                                val code = (HidKeyCodes.KEY_F1 + i - 1).toByte()
                                KeyButton(
                                    label = "F$i",
                                    onClick = { viewModel.sendSingleKeyCode(code, "F$i") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Special Symbols Grid (Collapsible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSymbolsGrid = !showSymbolsGrid },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bảng Ký Tự Đặc Biệt & Lập Trình (~ ! @ # $ % ^ & * _ + { } | : \" < > ?)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (showSymbolsGrid) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                AnimatedVisibility(visible = showSymbolsGrid) {
                    val symbolList = listOf(
                        '~', '`', '!', '@', '#', '$', '%', '^', '&', '*',
                        '(', ')', '-', '_', '=', '+', '[', '{', ']', '}',
                        '\\', '|', ';', ':', '\'', '"', ',', '<', '.', '>', '/', '?'
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        symbolList.chunked(8).forEach { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                chunk.forEach { sym ->
                                    SingleCharKey(
                                        char = sym,
                                        onClick = { viewModel.sendCharKey(sym) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SingleCharKey(
    char: Char,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(width = 38.dp, height = 46.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("key_char_$char"),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = char.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DualCharKey(
    topChar: Char,
    bottomChar: Char,
    isShifted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(width = 38.dp, height = 46.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("key_dual_$bottomChar"),
        color = if (isShifted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = topChar.toString(),
                fontSize = 10.sp,
                fontWeight = if (isShifted) FontWeight.Bold else FontWeight.Normal,
                color = if (isShifted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = bottomChar.toString(),
                fontSize = 14.sp,
                fontWeight = if (!isShifted) FontWeight.Bold else FontWeight.Normal,
                color = if (!isShifted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun KeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("key_btn_$label"),
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun ModifierToggleButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag(testTag),
        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = if (isActive) 3.dp else 1.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}
