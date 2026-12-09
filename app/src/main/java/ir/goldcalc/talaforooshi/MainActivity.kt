package ir.goldcalc.talaforooshi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val Black = Color(0xFF090A0D)
private val Panel = Color(0xFF17191F)
private val Gold = Color(0xFFE2BD67)
private val White = Color(0xFFF5F0E5)
private val Muted = Color(0xFF9A9DA5)
private val GoldSoft = Color(0xFF342B1B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GoldCalculatorApp() }
    }
}

private enum class CalcPage(val title: String) {
    HOME("خانه"), SELL("محاسبه فروش"), BUY("محاسبه خرید"),
    MELT("آب‌شده و عیار"), CONVERT("تبدیل عیار"), BASIC("ماشین حساب"), HISTORY("سوابق")
}
private fun dec(s: String): BigDecimal = try {
    BigDecimal(s.trim().replace(",", "").replace("٫", ".").ifBlank { "0" })
} catch (_: Exception) { BigDecimal.ZERO }
private fun fmt(v: BigDecimal): String {
    val n = v.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    return DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US)).format(n)
}
private fun pct(v: BigDecimal, p: BigDecimal) =
    v.multiply(p).divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)

@Composable
private fun GoldCalculatorApp() {
    var page by remember { mutableStateOf(CalcPage.HOME) }
    var history by remember { mutableStateOf(listOf<String>()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        history = context.getSharedPreferences("calc_history", 0)
            .getString("items", "").orEmpty().split("\n").filter { it.isNotBlank() }
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Black, surface = Panel, primary = Gold,
        onPrimary = Black, onBackground = White, onSurface = White
    )) {
        Scaffold(
            containerColor = Black,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111318), tonalElevation = 0.dp) {
                    val tabs = listOf(CalcPage.HOME, CalcPage.SELL, CalcPage.BUY, CalcPage.BASIC)
                    tabs.forEach { item ->
                        val icon = when (item) {
                            CalcPage.HOME -> Icons.Outlined.Home
                            CalcPage.SELL, CalcPage.BASIC -> Icons.Outlined.Calculate
                            else -> Icons.Outlined.ShoppingCart
                        }
                        NavigationBarItem(
                            selected = page == item, onClick = { page = item },
                            icon = { Icon(icon, contentDescription = item.title) },
                            label = { Text(item.title, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Black, selectedTextColor = Gold,
                                indicatorColor = Gold, unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { inset ->
            Column(Modifier.fillMaxSize().padding(inset).background(Black)) {
                if (page == CalcPage.HOME) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFF5DFA0), Gold, Color(0xFF98702D)))),
                            contentAlignment = Alignment.Center) {
                            Text("◆", color = Black, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("ماشین حساب طلافروشی", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("محاسبات تخصصی طلا • نسخه شخصی", color = Muted, fontSize = 10.sp)
                        }
                        Text("آفلاین", color = Gold, fontSize = 10.sp,
                            modifier = Modifier.clip(CircleShape).background(GoldSoft).padding(horizontal = 11.dp, vertical = 7.dp))
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { page = CalcPage.HOME }) { Text("‹  خانه", color = Gold) }
                        Text(page.title, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 17.dp).padding(bottom = 18.dp)) {
                    when (page) {
                        CalcPage.HOME -> {
                            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                                BrandMark(Modifier.size(54.dp))
                                Spacer(Modifier.width(13.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("ماشین حساب طلافروشی", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("محاسبات تخصصی طلا • نسخه شخصی", color = Muted, fontSize = 10.sp)
                                }
                                Text("آفلاین", color = Gold, fontSize = 10.sp, modifier = Modifier.clip(CircleShape).background(GoldSoft).padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF49391E), Color(0xFF282217), Color(0xFF17191F))))
                                .padding(21.dp)) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("داشبورد طلافروشی", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("محاسبه‌های روزانه،\nساده و دقیق", color = White, fontSize = 23.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                                        }
                                        BrandMark(Modifier.size(76.dp))
                                    }
                                    Text("فروش، خرید، آب‌شده و تبدیل عیار در یک محیط حرفه‌ای", color = Color(0xFFC7BDA8), fontSize = 11.sp, modifier = Modifier.padding(top = 9.dp))
                                    Button(onClick = { page = CalcPage.SELL }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Black), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 17.dp).height(49.dp)) {
                                        Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(19.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("شروع محاسبه فروش", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 21.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("ابزارهای کاربردی", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Text("۶ ابزار", color = Muted, fontSize = 10.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MenuCard("محاسبه فروش", Icons.Outlined.Calculate, Modifier.weight(1f)) { page = CalcPage.SELL }
                                MenuCard("محاسبه خرید", Icons.Outlined.ShoppingCart, Modifier.weight(1f)) { page = CalcPage.BUY }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MenuCard("آب‌شده و عیار", Icons.Outlined.Scale, Modifier.weight(1f)) { page = CalcPage.MELT }
                                MenuCard("تبدیل عیار", Icons.Outlined.SwapHoriz, Modifier.weight(1f)) { page = CalcPage.CONVERT }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MenuCard("ماشین حساب", Icons.Outlined.Calculate, Modifier.weight(1f)) { page = CalcPage.BASIC }
                                MenuCard("سوابق محاسبات", Icons.Outlined.History, Modifier.weight(1f)) { page = CalcPage.HISTORY }
                            }
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(19.dp), modifier = Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 8.dp)) {
                                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.History, contentDescription = null, tint = Gold)
                                    }
                                    Spacer(Modifier.width(11.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("آخرین محاسبات", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(if (history.isEmpty()) "هنوز محاسبه‌ای ذخیره نشده است" else history.first(), color = Muted, fontSize = 10.sp, maxLines = 1)
                                    }
                                    TextButton(onClick = { page = CalcPage.HISTORY }) { Text("مشاهده", color = Gold, fontSize = 11.sp) }
                                }
                            }
                            Text("محاسبات آفلاین • مالیات دستی و پیش‌فرض صفر", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp))
                        }
                        CalcPage.SELL -> SellScreen { saveResult(context, it) { history = it } }
                        CalcPage.BUY -> BuyScreen { saveResult(context, it) { history = it } }
                        CalcPage.MELT -> MeltScreen { saveResult(context, it) { history = it } }
                        CalcPage.CONVERT -> ConvertScreen { saveResult(context, it) { history = it } }
                        CalcPage.BASIC -> BasicScreen { saveResult(context, it) { history = it } }
                        CalcPage.HISTORY -> HistoryScreen(history)
                    }
                }
            }
        }
    }
}
private fun saveResult(context: android.content.Context, line: String, update: (List<String>) -> Unit) {
    val prefs = context.getSharedPreferences("calc_history", 0)
    val list = (listOf(line) + prefs.getString("items", "")!!.split("\n").filter { it.isNotBlank() }).take(100)
    prefs.edit().putString("items", list.joinToString("\n")).apply()
    update(list)
}
@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(18.dp))
        .background(Brush.linearGradient(listOf(Color(0xFFF4D98F), Color(0xFFC3953E), Color(0xFF765322)))),
        contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().padding(5.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF111318)), contentAlignment = Alignment.Center) {
            Text("◆", color = Color(0xFFE2BD67), fontSize = 43.sp, fontWeight = FontWeight.Black)
            Icon(Icons.Outlined.Calculate, contentDescription = "الماس و ماشین حساب", tint = Color(0xFF17191F), modifier = Modifier.size(24.dp))
        }
    }
}
@Composable
private fun MenuCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.padding(vertical = 5.dp).height(108.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(19.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(GoldSoft),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
            }
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { onValue(it.filter { c -> c.isDigit() || c == '.' || c == ',' }) },
        label = { Text(label, color = Muted) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold, unfocusedBorderColor = Color(0xFF393D45),
            focusedTextColor = White, unfocusedTextColor = White,
            cursorColor = Gold, focusedLabelColor = Gold,
            focusedContainerColor = Panel, unfocusedContainerColor = Panel
        )
    )
}
@Composable
private fun ResultPanel(label: String, result: BigDecimal, onSave: (() -> Unit)? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF292416)),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text(label, color = Muted, fontSize = 13.sp)
            Text(fmt(result), color = Gold, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("تومان", color = Muted, fontSize = 11.sp)
            if (onSave != null) TextButton(onClick = onSave) { Text("ذخیره در سوابق", color = Gold) }
        }
    }
}
@Composable
private fun SellScreen(save: (String) -> Unit) {
    var weight by remember { mutableStateOf("1") }
    var price by remember { mutableStateOf("") }
    var wage by remember { mutableStateOf("0") }
    var profit by remember { mutableStateOf("0") }
    var tax by remember { mutableStateOf("0") }
    val base = dec(weight).multiply(dec(price))
    val withWage = base.add(pct(base, dec(wage)))
    val beforeTax = withWage.add(pct(withWage, dec(profit)))
    val taxAmount = pct(beforeTax.subtract(base), dec(tax))
    val total = beforeTax.add(taxAmount)
    Text("اجرت و سود به‌ترتیب روی مبلغ محاسبه می‌شوند.", color = Muted, fontSize = 12.sp)
    NumberField("وزن (گرم)", weight) { weight = it }
    NumberField("قیمت هر گرم ۱۸ عیار (تومان)", price) { price = it }
    NumberField("درصد اجرت (دستی)", wage) { wage = it }
    NumberField("درصد سود (دستی)", profit) { profit = it }
    NumberField("درصد مالیات (دستی؛ پیش‌فرض صفر)", tax) { tax = it }
    ResultPanel("مبلغ نهایی فروش", total) {
        save("فروش | وزن " + weight + " | مبلغ " + fmt(total) + " تومان")
    }
    Text("اصل طلا: " + fmt(base) + " • مالیات محاسبه‌شده: " + fmt(taxAmount),
        color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
}
@Composable
private fun BuyScreen(save: (String) -> Unit) {
    var weight by remember { mutableStateOf("1") }
    var price by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("0") }
    val base = dec(weight).multiply(dec(price))
    val total = base.subtract(pct(base, dec(discount)))
    NumberField("وزن (گرم)", weight) { weight = it }
    NumberField("قیمت هر گرم (تومان)", price) { price = it }
    NumberField("درصد کسری / تخفیف (دستی)", discount) { discount = it }
    ResultPanel("مبلغ پرداختی خرید", total) {
        save("خرید | وزن " + weight + " | مبلغ " + fmt(total) + " تومان")
    }
}
@Composable
private fun MeltScreen(save: (String) -> Unit) {
    var weight by remember { mutableStateOf("") }
    var assay by remember { mutableStateOf("750") }
    val equivalent = dec(weight).multiply(dec(assay)).divide(BigDecimal("750"), 8, RoundingMode.HALF_UP)
    val pure = dec(weight).multiply(dec(assay)).divide(BigDecimal("1000"), 8, RoundingMode.HALF_UP)
    NumberField("وزن آب‌شده (گرم)", weight) { weight = it }
    NumberField("عیار اعلامی (مثلاً 740)", assay) { assay = it }
    ResultPanel("وزن معادل طلای ۱۸ عیار", equivalent) {
        save("آب‌شده | معادل ۱۸ عیار " + fmt(equivalent) + " گرم")
    }
    Text("وزن طلای خالص: " + fmt(pure) + " گرم", color = Muted, modifier = Modifier.padding(top = 8.dp))
}
@Composable
private fun ConvertScreen(save: (String) -> Unit) {
    var weight by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("750") }
    var to by remember { mutableStateOf("585") }
    val result = if (dec(to).compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO
        else dec(weight).multiply(dec(from)).divide(dec(to), 8, RoundingMode.HALF_UP)
    NumberField("وزن اولیه (گرم)", weight) { weight = it }
    NumberField("عیار مبدأ", from) { from = it }
    NumberField("عیار مقصد", to) { to = it }
    ResultPanel("وزن معادل با عیار مقصد", result) {
        save("تبدیل عیار | " + fmt(result) + " گرم")
    }
}
@Composable
private fun BasicScreen(save: (String) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var op by remember { mutableStateOf("+") }
    val x = dec(a); val y = dec(b)
    val result = when (op) {
        "+" -> x.add(y)
        "−" -> x.subtract(y)
        "×" -> x.multiply(y)
        else -> if (y.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else x.divide(y, 8, RoundingMode.HALF_UP)
    }
    NumberField("عدد اول", a) { a = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("+", "−", "×", "÷").forEach { s ->
            FilterChip(selected = op == s, onClick = { op = s }, label = { Text(s) })
        }
    }
    NumberField("عدد دوم", b) { b = it }
    ResultPanel("نتیجه", result) {
        save("ماشین حساب | " + a + " " + op + " " + b + " = " + fmt(result))
    }
}

@Composable
private fun HistoryScreen(items: List<String>) {
    Text("سوابق محاسبات", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
    if (items.isEmpty()) {
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
            Text("هنوز محاسبه‌ای ذخیره نشده است.", color = Muted,
                modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center)
        }
    } else items.forEachIndexed { index, item ->
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text("${index + 1}.  $item", color = White, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
        }
    }
}
