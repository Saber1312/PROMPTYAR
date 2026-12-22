package com.promptyar.desktop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private val Navy = Color(0xFF101A35)
private val Panel = Color(0xFF182544)
private val Panel2 = Color(0xFF263657)
private val Accent = Color(0xFF8982FF)
private val Ink = Color(0xFFF2F4FF)
private val Muted = Color(0xFF9EABC7)

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "PROMPTYAR DESKTOP", state = androidx.compose.ui.window.rememberWindowState(width = 1280.dp, height = 820.dp)) { App() }
}

@Composable
private fun App() {
    var page by remember { mutableStateOf("استودیو پرامپت") }
    var prompt by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<String>()) }
    var light by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val bg = if (light) Color(0xFFF1F4FB) else Navy
    val panel = if (light) Color.White else Panel
    val fg = if (light) Color(0xFF17213B) else Ink
    val muted = if (light) Color(0xFF65718A) else Muted

    MaterialTheme {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(Modifier.fillMaxSize().background(bg)) {
                Column(Modifier.width(245.dp).fillMaxHeight().background(panel).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Accent, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.AutoAwesome, null, tint = Color.White) }
                        Spacer(Modifier.width(10.dp))
                        Column { Text("PROMPTYAR", color = fg, fontWeight = FontWeight.Black, fontSize = 18.sp); Text("نسخه دسکتاپ", color = muted, fontSize = 11.sp) }
                    }
                    Spacer(Modifier.height(16.dp))
                    listOf("استودیو پرامپت", "کتابخانه من", "تاریخچه", "تنظیمات").forEach { item ->
                        val selected = page == item
                        Row(Modifier.fillMaxWidth().background(if (selected) Panel2 else Color.Transparent, RoundedCornerShape(12.dp)).clickable { page = item }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(when(item) { "استودیو پرامپت" -> Icons.Default.AutoAwesome; "کتابخانه من" -> Icons.Default.CollectionsBookmark; "تاریخچه" -> Icons.Default.History; else -> Icons.Default.Settings }, null, tint = if (selected) Accent else muted)
                            Spacer(Modifier.width(12.dp)); Text(item, color = if (selected) fg else muted, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("ساخته‌شده برای ایده‌های بزرگ", color = muted, fontSize = 11.sp)
                    Text("نسخه ۱.۰.۰", color = muted, fontSize = 10.sp)
                }
                Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 34.dp, vertical = 26.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(page, color = fg, fontSize = 27.sp, fontWeight = FontWeight.Bold); Text("فضایی حرفه‌ای برای ساخت، بهبود و نگهداری پرامپت‌ها", color = muted, fontSize = 13.sp) }
                        Text("●", color = Color(0xFF55D6A5), fontSize = 14.sp); Spacer(Modifier.width(7.dp)); Text("آماده به کار", color = muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(24.dp))
                    when (page) {
                        "استودیو پرامپت" -> {
                            Text("ایده‌ات را به یک پرامپت حرفه‌ای تبدیل کن", color = fg, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(14.dp))
                            CardBox(panel) {
                                Text("موضوع یا درخواستت را بنویس", color = fg, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Editor(prompt, { prompt = it }, "مثلاً: یک برنامه بازاریابی برای فروشگاه آنلاین طراحی کن...", 130.dp, fg, muted)
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ActionButton("ساخت پرامپت", Icons.Default.AutoAwesome) {
                                        result = if (prompt.isBlank()) "ابتدا موضوع یا درخواستت را وارد کن." else "نقش: یک متخصص باتجربه و دقیق هستی.\n\nهدف: $prompt\n\nدستورالعمل‌ها:\n- پاسخ را مرحله‌به‌مرحله و کاربردی ارائه کن.\n- فرضیات را شفاف بیان کن و در صورت نیاز سؤال بپرس.\n- خروجی را با ساختار منظم و مثال‌های مناسب بنویس.\n- از توضیحات مبهم و کلی پرهیز کن."
                                    }
                                    OutlinedButton(onClick = { prompt = ""; result = "" }) { Text("پاک کردن") }
                                }
                            }
                            if (result.isNotBlank()) {
                                Spacer(Modifier.height(18.dp))
                                CardBox(panel) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("پرامپت آماده", color = fg, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        TextButton(onClick = { clipboard.setText(AnnotatedString(result)) }) { Text("کپی", color = Accent) }
                                        TextButton(onClick = { history = listOf(result) + history }) { Text("ذخیره", color = Accent) }
                                    }
                                    Text(result, color = fg, lineHeight = 25.sp)
                                }
                            }
                        }
                        "کتابخانه من" -> CardBox(panel) { Text("کتابخانه پرامپت‌ها", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(8.dp)); Text("پرامپت‌های ذخیره‌شده در این نشست در بخش تاریخچه نمایش داده می‌شوند.", color = muted) }
                        "تاریخچه" -> CardBox(panel) {
                            Text("آخرین پرامپت‌های ذخیره‌شده", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(12.dp))
                            if (history.isEmpty()) Text("هنوز موردی ذخیره نشده است.", color = muted)
                            history.forEachIndexed { index, item ->
                                Text("${index + 1}. ${item.take(140)}", color = fg, modifier = Modifier.fillMaxWidth().clickable { result = item; page = "استودیو پرامپت" }.padding(vertical = 9.dp))
                                Divider(color = Panel2)
                            }
                        }
                        else -> CardBox(panel) {
                            Text("تنظیمات ظاهری", color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("حالت روشن", color = fg, modifier = Modifier.weight(1f)); Switch(checked = light, onCheckedChange = { light = it }, colors = SwitchDefaults.colors(checkedThumbColor = Accent)) }
                            Text("زبان برنامه: فارسی", color = muted); Text("چیدمان: راست‌چین", color = muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBox(color: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(color, RoundedCornerShape(18.dp)).padding(22.dp), content = content)
}

@Composable
private fun Editor(value: String, onValue: (String) -> Unit, hint: String, height: Dp, fg: Color, muted: Color) {
    Box(Modifier.fillMaxWidth().height(height).background(Panel2.copy(alpha = 0.55f), RoundedCornerShape(12.dp)).padding(14.dp)) {
        if (value.isEmpty()) Text(hint, color = muted)
        BasicTextField(value, onValue, modifier = Modifier.fillMaxSize(), textStyle = androidx.compose.ui.text.TextStyle(color = fg, fontSize = 14.sp, lineHeight = 23.sp))
    }
}

@Composable
private fun ActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(backgroundColor = Accent, contentColor = Color.White), shape = RoundedCornerShape(11.dp)) {
        Icon(icon, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(8.dp)); Text(label)
    }
}
