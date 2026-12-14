package com.digitalkhata.pro

import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Blue = Color(0xFF2563EB)
private val Navy = Color(0xFF142B4A)
private val Pale = Color(0xFFF4F7FD)
private val Green = Color(0xFF15945B)
private val Orange = Color(0xFFE58A19)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KhataApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhataApp() {
    val context = LocalContext.current
    val dao = remember { KhataDatabase.get(context).dao() }
    val scope = rememberCoroutineScope()
    val customers by dao.customers().collectAsState(initial = emptyList())
    val entries by dao.entries().collectAsState(initial = emptyList())
    var page by remember { mutableStateOf("home") }
    var english by remember { mutableStateOf(false) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var showEntry by remember { mutableStateOf(false) }
    var entryType by remember { mutableStateOf("DUE") }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }

    val totalDue = entries.filter { it.type == "DUE" }.sumOf { it.amount } -
            entries.filter { it.type == "PAYMENT" }.sumOf { it.amount }
    val totalExpenses = entries.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val fmt: (Double) -> String = { "৳" + String.format(Locale.US, "%,.2f", it) }
    val title = if (english) "Digital Khata Pro" else "ডিজিটাল খাতা প্রো"

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, secondary = Green, background = Pale, surface = Color.White)
    ) {
        Scaffold(
            containerColor = Pale,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(title, fontWeight = FontWeight.Bold, color = Navy)
                            Text(if (english) "Smart shop accounting" else "স্মার্ট দোকান হিসাব", fontSize = 11.sp, color = Color.Gray)
                        }
                    },
                    actions = {
                        TextButton(onClick = { english = !english }) {
                            Text(if (english) "বাংলা" else "English", color = Blue)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(
                        Triple("home", if (english) "Home" else "হোম", Icons.Default.Home),
                        Triple("customers", if (english) "Customers" else "কাস্টমার", Icons.Default.People),
                        Triple("history", if (english) "History" else "লেনদেন", Icons.Default.ReceiptLong),
                        Triple("reports", if (english) "Reports" else "রিপোর্ট", Icons.Default.BarChart),
                        Triple("settings", if (english) "Settings" else "সেটিংস", Icons.Default.Settings)
                    ).forEach { (key, label, icon) ->
                        NavigationBarItem(
                            selected = page == key,
                            onClick = { page = key },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (page == "customers" || page == "home") {
                    FloatingActionButton(onClick = { showAddCustomer = true }, containerColor = Blue, contentColor = Color.White) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add customer")
                    }
                }
            }
        ) { padding ->
            when (page) {
                "home" -> HomeScreen(
                    Modifier.padding(padding), customers.size, totalDue, totalExpenses, entries.size, fmt, english,
                    onDue = { entryType = "DUE"; showEntry = true },
                    onPayment = { entryType = "PAYMENT"; showEntry = true },
                    onExpense = { entryType = "EXPENSE"; showEntry = true },
                    recent = entries.take(5)
                )
                "customers" -> Column(Modifier.padding(padding).padding(16.dp)) {
                    OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(if (english) "Search customer" else "কাস্টমার খুঁজুন") },
                        leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                    Spacer(Modifier.height(10.dp))
                    LazyColumn {
                        items(customers.filter { it.name.contains(query, true) || it.phone.contains(query) }) { customer ->
                            CustomerRow(customer, scope, dao, fmt, english) {
                                selectedCustomer = customer
                                entryType = "DUE"
                                showEntry = true
                            }
                        }
                    }
                }
                "history" -> LazyColumn(Modifier.padding(padding).padding(16.dp)) {
                    items(entries) { e ->
                        val person = customers.firstOrNull { it.id == e.customerId }
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (e.type == "DUE") "বাকি • ${person?.name ?: "—"}" else if (e.type == "PAYMENT") "জমা • ${person?.name ?: "—"}" else "খরচ")
                                    Text(e.note, color = Color.Gray, fontSize = 12.sp)
                                    Text(SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(e.createdAt)), color = Color.Gray, fontSize = 10.sp)
                                }
                                Text((if (e.type == "DUE") "+" else "−") + fmt(e.amount), color = if (e.type == "DUE") Orange else Green, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                "reports" -> ReportScreen(Modifier.padding(padding), totalDue, totalExpenses, entries, fmt, english) {
                    createPdf(context, entries, customers.map { it.name }, totalDue, totalExpenses)
                }
                else -> SettingsScreen(Modifier.padding(padding), english,
                    onLock = { showBiometric(context) },
                    onBackup = { Toast.makeText(context, "Backup export: use Android app storage backup in next build.", Toast.LENGTH_LONG).show() },
                    onRestore = { Toast.makeText(context, "Restore import will be enabled in next build.", Toast.LENGTH_LONG).show() }
                )
            }
        }
    }

    if (showAddCustomer) {
        AlertDialog(
            onDismissRequest = { showAddCustomer = false },
            title = { Text(if (english) "New customer" else "নতুন কাস্টমার") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(customerName, { customerName = it }, label = { Text(if (english) "Name" else "নাম") })
                    OutlinedTextField(phone, { phone = it }, label = { Text(if (english) "Phone" else "মোবাইল") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (customerName.isNotBlank()) scope.launch {
                        dao.addCustomer(Customer(name = customerName.trim(), phone = phone.trim()))
                        customerName = ""; phone = ""; showAddCustomer = false
                    }
                }) { Text(if (english) "Save" else "সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showAddCustomer = false }) { Text(if (english) "Cancel" else "বাতিল") } }
        )
    }

    if (showEntry) {
        AlertDialog(
            onDismissRequest = { showEntry = false; amount = ""; note = "" },
            title = { Text(when(entryType) { "DUE" -> if (english) "Add due" else "বাকি যোগ"; "PAYMENT" -> if (english) "Receive payment" else "টাকা জমা"; else -> if (english) "Add expense" else "খরচ যোগ" }) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (entryType != "EXPENSE") {
                        var chosenId by remember { mutableStateOf(selectedCustomer?.id ?: customers.firstOrNull()?.id) }
                        if (customers.isEmpty()) Text(if (english) "Add a customer first." else "আগে একজন কাস্টমার যোগ করুন।")
                        else {
                            customers.forEach { c ->
                                Row(Modifier.fillMaxWidth().clickable { chosenId = c.id }, verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = chosenId == c.id, onClick = { chosenId = c.id })
                                    Text(c.name)
                                }
                            }
                        }
                        OutlinedTextField(amount, { amount = it }, label = { Text(if (english) "Amount (BDT)" else "টাকার পরিমাণ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(note, { note = it }, label = { Text(if (english) "Note / item" else "বিবরণ / পণ্য") })
                        TextButton(onClick = {
                            val value = amount.toDoubleOrNull()
                            if (value != null && value > 0 && chosenId != null) scope.launch {
                                dao.addEntry(LedgerEntry(customerId = chosenId!!, amount = value, type = entryType, note = note))
                                showEntry = false; amount = ""; note = ""; selectedCustomer = null
                            }
                        }) { Text(if (english) "Save transaction" else "লেনদেন সংরক্ষণ") }
                    } else {
                        OutlinedTextField(amount, { amount = it }, label = { Text("টাকার পরিমাণ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(note, { note = it }, label = { Text("খরচের বিবরণ") })
                        TextButton(onClick = {
                            val value = amount.toDoubleOrNull()
                            if (value != null && value > 0) scope.launch {
                                dao.addEntry(LedgerEntry(customerId = 0, amount = value, type = "EXPENSE", note = note))
                                showEntry = false; amount = ""; note = ""
                            }
                        }) { Text("খরচ সংরক্ষণ") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showEntry = false }) { Text(if (english) "Close" else "বন্ধ") } }
        )
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier, count: Int, due: Double, expense: Double, txCount: Int,
    fmt: (Double) -> String, english: Boolean, onDue: () -> Unit, onPayment: () -> Unit,
    onExpense: () -> Unit, recent: List<LedgerEntry>
) {
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Blue), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(if (english) "TOTAL OUTSTANDING" else "মোট বকেয়া পাওনা", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                    Text(fmt(due), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text((if (english) "Customers: " else "মোট কাস্টমার: ") + count, color = Color.White.copy(alpha = .85f))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(Modifier.weight(1f), if (english) "Expenses" else "মোট খরচ", fmt(expense), Orange)
                StatCard(Modifier.weight(1f), if (english) "Transactions" else "লেনদেন", txCount.toString(), Green)
            }
        }
        item { Text(if (english) "Quick actions" else "দ্রুত কাজ", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(Modifier.weight(1f), if (english) "Add due" else "বাকি যোগ", Icons.Default.Add, onDue)
                ActionButton(Modifier.weight(1f), if (english) "Payment" else "টাকা জমা", Icons.Default.Payments, onPayment)
                ActionButton(Modifier.weight(1f), if (english) "Expense" else "খরচ", Icons.Default.Receipt, onExpense)
            }
        }
        item { Text(if (english) "Recent activity" else "সাম্প্রতিক লেনদেন", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy) }
        items(recent) { e ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (e.type == "DUE") "বাকি" else if (e.type == "PAYMENT") "জমা" else "খরচ")
                    Text(fmt(e.amount), color = if (e.type == "DUE") Orange else Green, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
}

@Composable
fun ActionButton(modifier: Modifier, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Card(modifier.clickable { action() }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(5.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CustomerRow(customer: Customer, scope: kotlinx.coroutines.CoroutineScope, dao: KhataDao, fmt: (Double) -> String, english: Boolean, onAddDue: () -> Unit) {
    var balance by remember { mutableStateOf(0.0) }
    LaunchedEffect(customer.id) { balance = dao.balance(customer.id) }
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccountCircle, null, tint = Blue, modifier = Modifier.size(38.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(customer.name, fontWeight = FontWeight.Bold)
                Text(customer.phone.ifBlank { if (english) "No phone" else "মোবাইল নেই" }, color = Color.Gray, fontSize = 12.sp)
                Text((if (english) "Balance: " else "বাকি: ") + fmt(balance), color = if (balance > 0) Orange else Green, fontSize = 12.sp)
            }
            IconButton(onClick = onAddDue) { Icon(Icons.Default.AddCircle, null, tint = Blue) }
        }
    }
}

@Composable
fun ReportScreen(modifier: Modifier, due: Double, expenses: Double, entries: List<LedgerEntry>, fmt: (Double) -> String, english: Boolean, onPdf: () -> Unit) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (english) "Business summary" else "ব্যবসার সারসংক্ষেপ", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        StatCard(Modifier.fillMaxWidth(), if (english) "Outstanding balance" else "মোট বকেয়া", fmt(due), Blue)
        StatCard(Modifier.fillMaxWidth(), if (english) "Total expenses" else "মোট খরচ", fmt(expenses), Orange)
        StatCard(Modifier.fillMaxWidth(), if (english) "Total transactions" else "মোট লেনদেন", entries.size.toString(), Green)
        Button(onClick = onPdf, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PictureAsPdf, null); Spacer(Modifier.width(8.dp)); Text(if (english) "Create PDF report" else "PDF রিপোর্ট তৈরি")
        }
        Text(if (english) "Date range filters and monthly comparisons will be added in the next iteration." else "তারিখভিত্তিক ফিল্টার ও মাসিক তুলনা পরবর্তী সংস্করণে যুক্ত হবে।", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun SettingsScreen(modifier: Modifier, english: Boolean, onLock: () -> Unit, onBackup: () -> Unit, onRestore: () -> Unit) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (english) "Security & data" else "নিরাপত্তা ও ডেটা", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        OutlinedButton(onClick = onLock, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text(if (english) "Fingerprint lock test" else "ফিঙ্গারপ্রিন্ট পরীক্ষা") }
        OutlinedButton(onClick = onBackup, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.CloudUpload, null); Spacer(Modifier.width(8.dp)); Text(if (english) "Backup data" else "ব্যাকআপ") }
        OutlinedButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Restore, null); Spacer(Modifier.width(8.dp)); Text(if (english) "Restore data" else "রিস্টোর") }
        Text(if (english) "Keep a separate backup before changing or resetting your phone." else "ফোন পরিবর্তন বা রিসেট করার আগে আলাদা ব্যাকআপ রাখুন।", color = Color.Gray, fontSize = 12.sp)
    }
}

fun showBiometric(context: android.content.Context) {
    val manager = BiometricManager.from(context)
    if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) != BiometricManager.BIOMETRIC_SUCCESS) {
        Toast.makeText(context, "এই ডিভাইসে বায়োমেট্রিক সুবিধা প্রস্তুত নেই।", Toast.LENGTH_LONG).show()
        return
    }
    val executor = ContextCompat.getMainExecutor(context)
    val prompt = BiometricPrompt(context as FragmentActivity, executor, object : BiometricPrompt.AuthenticationCallback() {})
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Digital Khata Pro")
        .setSubtitle("Authenticate to continue")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        .build()
    prompt.authenticate(info)
}

fun createPdf(context: android.content.Context, entries: List<LedgerEntry>, names: List<String>, due: Double, expenses: Double) {
    val pdf = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdf.startPage(pageInfo)
    val paint = Paint().apply { textSize = 18f; isFakeBoldText = true }
    page.canvas.drawText("Digital Khata Pro - Business Report", 40f, 55f, paint)
    paint.textSize = 13f; paint.isFakeBoldText = false
    page.canvas.drawText("Outstanding: BDT ${"%.2f".format(due)}", 40f, 95f, paint)
    page.canvas.drawText("Expenses: BDT ${"%.2f".format(expenses)}", 40f, 120f, paint)
    page.canvas.drawText("Transactions: ${entries.size}", 40f, 145f, paint)
    var y = 190f
    entries.take(30).forEach { e ->
        page.canvas.drawText("${Date(e.createdAt)} | ${e.type} | BDT ${"%.2f".format(e.amount)} | ${e.note.take(24)}", 40f, y, paint)
        y += 20f
    }
    pdf.finishPage(page)
    val file = File(context.cacheDir, "digital-khata-report.pdf")
    file.outputStream().use { pdf.writeTo(it) }
    pdf.close()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(context, context.packageName + ".provider", file))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share PDF report"))
}
