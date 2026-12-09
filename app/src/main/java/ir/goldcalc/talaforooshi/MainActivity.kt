package ir.goldcalc.talaforooshi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val Black = Color(0xFF101010)
private val Panel = Color(0xFF1D1D1D)
private val Gold = Color(0xFFD6B45A)
private val White = Color(0xFFF4F0E5)
private val Muted = Color(0xFFB8B1A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GoldCalculatorApp() }
    }
}

private enum class CalcPage(val title: String) {
    HOME("خانه"), SELL("محاسبه فروش"), BUY("محاسبه خرید"),
    MELT("آب‌شده و عیار"), CONVERT("تبدیل عیار"), BASIC("ماشین حساب")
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
            .getString("items", "")!!.split("\n").filter { it.isNotBlank() }
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Black, surface = Panel, primary = Gold,
        onPrimary = Black, onBackground = White, onSurface = White
    )) {
        Column(Modifier.fillMaxSize().background(Black).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("◆", color = Gold, fontSize = 30.sp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("ماشین حساب طلافروشی", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("محاسبات دقیق • نسخه شخصی", color = Muted, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            if (page == CalcPage.HOME) {
                Text("ابزار محاسبه را انتخاب کن", color = White, fontSize = 17.sp)
                Spacer(Modifier.height(12.dp))
                CalcPage.entries.filter { it != CalcPage.HOME }.forEach { item ->
                    MenuCard(item.title) { page = item }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { page = CalcPage.HOME }) { Text("بازگشت", color = Gold) }
                    Text(page.title, color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    when (page) {
                        CalcPage.SELL -> SellScreen { saveResult(context, it) { history = it } }
                        CalcPage.BUY -> BuyScreen { saveResult(context, it) { history = it } }
                        CalcPage.MELT -> MeltScreen { saveResult(context, it) { history = it } }
                        CalcPage.CONVERT -> ConvertScreen { saveResult(context, it) { history = it } }
                        CalcPage.BASIC -> BasicScreen { saveResult(context, it) { history = it } }
                        else -> Unit
                    }
                }
            }
            Text("تومان • درصدها دستی • مالیات پیش‌فرض صفر", color = Muted,
                fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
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
private fun MenuCard(title: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("◆", color = Gold, fontSize = 18.sp)
            Spacer(Modifier.width(12.dp))
            Text(title, color = White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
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
            focusedBorderColor = Gold, unfocusedBorderColor = Muted,
            focusedTextColor = White, unfocusedTextColor = White,
            cursorColor = Gold, focusedLabelColor = Gold
        )
    )
}
@Composable
private fun ResultPanel(label: String, result: BigDecimal, onSave: (() -> Unit)? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF292416)),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Muted, fontSize = 13.sp)
            Text(fmt(result), color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Bold)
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
