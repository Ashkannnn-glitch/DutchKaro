package app.dutchkaro.ledger

import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val worker = Executors.newSingleThreadExecutor()
    private val vault by lazy { Vault(this) }
    private lateinit var page: LinearLayout
    private lateinit var scroller: ScrollView
    private var bills = emptyList<Bill>()
    private var dark = false
    private val navigateBack = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (!busy) back?.invoke()
        }
    }
    private var busy = true
        set(value) {
            field = value
            navigateBack.isEnabled = value || back != null
        }
    private var back: (() -> Unit)? = null
        set(value) {
            field = value
            navigateBack.isEnabled = busy || value != null
        }
    private var tab = 0
    private val displayDate = DateTimeFormatter.ofPattern("d MMM yyyy")
    private fun color(light: String, night: String) = Color.parseColor(if (dark) night else light)
    private val bg get() = color("#F5F7F6", "#080A0E")
    private val paper get() = color("#FFFFFF", "#12161D")
    private val ink get() = color("#192E30", "#F3F6FC")
    private val muted get() = color("#566C6C", "#ABB6C7")
    private val accent get() = color("#007455", "#83BBFF")
    private val primary get() = color("#007756", "#2264D8")
    private val line get() = color("#DCE5E2", "#2C3645")
    private val owe get() = color("#AA482C", "#FFA18F")
    private fun dp(n: Int) = (n * resources.displayMetrics.density).roundToInt()
    private fun rounded(fill: Int, border: Int = fill) = GradientDrawable().apply {
        cornerRadius = dp(13).toFloat()
        setColor(fill)
        setStroke(dp(1), border)
    }
    private fun LinearLayout.attach(view: View, gap: Int = 0, weight: Float = 0f) {
        addView(view, LinearLayout.LayoutParams(if (weight > 0) 0 else -1, -2, weight).apply {
            topMargin = dp(gap)
        })
    }
    private fun LinearLayout.txt(value: String, size: Int = 15, tint: Int = ink,
        bold: Boolean = false, gap: Int = 5, weight: Float = 0f): TextView =
        TextView(this@MainActivity).also {
            it.text = value
            it.textSize = size.toFloat()
            it.setTextColor(tint)
            it.setTypeface(Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL))
            attach(it, gap, weight)
        }
    private fun LinearLayout.row() = LinearLayout(this@MainActivity).also {
        it.gravity = Gravity.CENTER_VERTICAL
        attach(it)
    }
    private fun LinearLayout.card() = LinearLayout(this@MainActivity).also {
        it.orientation = LinearLayout.VERTICAL
        it.background = rounded(paper, line)
        it.setPadding(dp(16), dp(13), dp(16), dp(17))
        attach(it, 12)
    }
    private fun LinearLayout.action(name: String, filled: Boolean = false, weight: Float = 0f,
                                    run: () -> Unit): Button = Button(this@MainActivity).also {
        it.isAllCaps = false
        it.text = name
        it.setTextColor(if (filled) Color.WHITE else accent)
        it.textSize = 15f
        it.background = if (filled) rounded(primary) else rounded(paper, line)
        it.minHeight = dp(48)
        it.setPadding(dp(6), dp(8), dp(6), dp(8))
        it.setOnClickListener { if (!busy) run() }
        attach(it, 10, weight)
    }
    private fun LinearLayout.field(label: String, initial: String = "", numeric: Boolean = false,
                                   limit: Int = 60): EditText {
        txt(label, 13, muted, gap = 12)
        return EditText(this@MainActivity).also {
            it.inputType = if (numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            it.filters = arrayOf(InputFilter.LengthFilter(limit))
            it.setText(initial)
            it.contentDescription = label
            it.setTextColor(ink)
            it.textSize = 16f
            it.background = rounded(bg, line)
            it.setPadding(dp(12), dp(12), dp(12), dp(12))
            it.minHeight = dp(48)
            attach(it, 4)
        }
    }
    private fun LinearLayout.options(choices: List<String>): RadioGroup {
        val group = RadioGroup(this@MainActivity)
        choices.forEach { name ->
            group.addView(RadioButton(this@MainActivity).apply {
                id = View.generateViewId()
                text = name
                setTextColor(ink)
                minHeight = dp(44)
            })
        }
        group.check(group.getChildAt(0).id)
        attach(group, 5)
        return group
    }
    private fun RadioGroup.index() = indexOfChild(findViewById<View>(checkedRadioButtonId))
    private fun EditText.value() = text.toString().trim()
    private fun tell(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    private fun validated(block: () -> Unit) {
        try { block() } catch (e: IllegalArgumentException) { tell(e.message ?: "Check the amounts.") }
    }
    private fun screen(title: String, previous: (() -> Unit)? = null) {
        back = previous
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !dark
        scroller = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
            fitsSystemWindows = true
        }
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(32))
            if (previous != null) action("Back", run = previous)
            txt(title, 27, bold = true, gap = 12)
        }
        scroller.addView(page, ViewGroup.LayoutParams(-1, -2))
        setContentView(scroller)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, navigateBack)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        dark = getPreferences(0).getBoolean("night",
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        screen("DutchKaro")
        page.txt("Opening the local ledger…", tint = muted)
        worker.execute {
            val result = runCatching { vault.load() }
            runOnUiThread {
                if (!isDestroyed) {
                    busy = false
                    if (result.isFailure) {
                        page.removeAllViews()
                        page.txt("Could not open the ledger", 22, bold = true)
                        page.txt("Your file has been left untouched. Close the preview and try again.")
                    } else {
                        bills = result.getOrNull().orEmpty()
                        home()
                    }
                }
            }
        }
    }
    private fun save(next: List<Bill>) {
        if (busy) return
        busy = true
        worker.execute {
            val result = runCatching { vault.save(next) }
            runOnUiThread {
                busy = false
                if (isDestroyed) return@runOnUiThread
                if (result.isSuccess) {
                    bills = next
                    tab = 0
                    home()
                } else tell("Could not save. Your changes are still on this screen.")
            }
        }
    }
    override fun onDestroy() { worker.shutdown(); super.onDestroy() }
    private fun home() {
        screen("DutchKaro")
        with(page) {
            txt("OFFLINE PREVIEW   /   SAMPLE DATA ONLY", 12, muted, true)
            val debts = bills.flatMap { it.debts() }
            card().apply {
                txt("Personal spending · All dates", 14, muted)
                txt(rupees(bills.sumOf { it.shares.first() }), 32, bold = true)
                row().apply {
                    txt("To receive", 14, muted, gap = 16, weight = 1f)
                    txt("You owe", 14, muted, gap = 16, weight = 1f)
                }
                row().apply {
                    txt(rupees(debts.filter { it.collect }.sumOf { it.amount }), 19, accent, true, weight = 1f)
                    txt(rupees(debts.filterNot { it.collect }.sumOf { it.amount }), 19, owe, true, weight = 1f)
                }
            }
            action("Add expense", true) { newBill() }
            if (bills.isEmpty()) {
                card().apply {
                    txt("Start with three sample bills", 18, bold = true)
                    txt("See how a dinner, groceries and a cab ride affect your balances.", tint = muted)
                    action("Load sample bills") { save(sampleBills()) }
                }
            } else {
                row().apply {
                    action("History", tab == 0, 1f) { tab = 0; home() }
                    action("Friends", tab == 1, 1f) { tab = 1; home() }
                }
                if (tab == 0) bills.forEach { billRow(it) { home() } }
                else {
                    if (debts.isEmpty()) txt("No shared balances.", tint = muted)
                    debts.groupBy { it.friend.lowercase() }.forEach { (_, entries) ->
                        val friend = entries.first().friend
                        card().apply {
                            txt(friend, 18, bold = true)
                            entries.groupBy { it.collect }.forEach { (get, group) ->
                                txt((if (get) "Owes you  " else "You owe  ") + rupees(group.sumOf { it.amount }),
                                    16, if (get) accent else owe, true)
                            }
                            action("View bills") { friendHistory(friend) }
                        }
                    }
                }
            }
            action(if (dark) "Light mode" else "Dark mode") {
                dark = !dark
                getPreferences(0).edit().putBoolean("night", dark).apply()
                home()
            }
            if (bills.isNotEmpty()) action("Clear preview history") {
                AlertDialog.Builder(this@MainActivity).setTitle("Clear all local bills?")
                    .setMessage("This removes all preview records on this device.")
                    .setNegativeButton("Cancel", null).setPositiveButton("Clear") { _, _ -> save(emptyList()) }.show()
            }
            txt("On this device only. No bank connection or live settlement.", 13, muted, gap = 16)
        }
    }
    private fun LinearLayout.billRow(b: Bill, previous: () -> Unit) {
        card().apply {
            txt(b.title, 18, bold = true)
            txt("${displayDate.format(b.date)}  ·  ${b.people[b.payer]} paid ${rupees(b.total)}", 14, muted)
            txt("Your share   ${rupees(b.shares.first())}", 16, accent, true)
            action("View breakdown") { detail(b, previous) }
        }
    }
    private fun friendHistory(name: String) {
        screen(name) { home() }
        bills.forEach { b ->
            val debt = b.debts().find { it.friend.equals(name, true) } ?: return@forEach
            page.card().apply {
                txt(b.title, 17, bold = true)
                txt(displayDate.format(b.date), 14, muted)
                txt((if (debt.collect) "To receive " else "You owe ") + rupees(debt.amount),
                    18, if (debt.collect) accent else owe, true)
                action("Why this amount?") { detail(b) { friendHistory(name) } }
            }
        }
    }
    private fun detail(b: Bill, previous: () -> Unit) {
        screen(b.title, previous)
        page.txt("${displayDate.format(b.date)}  ·  ${b.people[b.payer]} paid ${rupees(b.total)}", tint = muted)
        if (b.note.isNotEmpty()) page.txt(b.note)
        b.people.forEachIndexed { i, name ->
            page.card().apply {
                txt("$name    ${rupees(b.shares[i])}", 18, accent, true)
                b.lines.forEach { line ->
                    val amount = line.split()[i]
                    if (amount > 0) {
                        val math = when (line.mode) {
                            Mode.EACH -> "${line.units[i]} × ${rupees(line.price)}"
                            Mode.SHARED -> "${rupees(line.price)} ÷ ${line.units.sum()}"
                            Mode.FIXED -> "Fixed"
                        }
                        txt("${line.name}   ·   $math   =   ${rupees(amount)}", 14, muted)
                    }
                }
            }
        }
    }

    private fun newBill() {
        screen("Add expense") { home() }
        val form = page.card()
        val shop = form.field("Shop or reason")
        val total = form.field("Total paid (₹)", numeric = true)
        val people = form.field("Friends, separated by commas", limit = 300)
        form.txt("You are included. Leave blank for a personal expense.", 13, muted)
        val note = form.field("Note (optional)", limit = 160)
        page.action("Continue", true) {
            validated {
                val names = listOf("You") + if (people.value().isEmpty()) emptyList()
                    else people.value().split(',').map { it.trim() }
                val amount = paise(total.value())
                require(amount > 0) { "Enter a positive total." }
                require(names.size <= 12) { "Use up to 11 friends in this preview." }
                val draft = Bill(shop.value(), LocalDate.now(), amount, names, 0,
                    listOf(Line("Bill", Mode.SHARED, amount, names.map { 1L })), note.value())
                val old = scroller
                val original = page
                val previous = back
                splitScreen(draft) {
                    scroller = old
                    page = original
                    back = previous
                    setContentView(scroller)
                }
            }
        }
    }

    private fun splitScreen(draft: Bill, previous: () -> Unit) {
        screen(draft.title, previous)
        val people = draft.people
        page.txt("Receipt total   ${rupees(draft.total)}", 18, accent, true)
        val top = page.card()
        top.txt("Who paid?", 17, bold = true)
        val payer = top.options(people)
        val items = mutableListOf<Line>()
        val lines = page.card()
        val tools = page.card()
        val summary = page.card()
        val submit = page.action("Review split", true) {
            validated {
                val bill = draft.copy(payer = payer.index(), lines = items.ifEmpty { draft.lines }.toList())
                val preview = people.mapIndexed { i, name -> "$name   ${rupees(bill.shares[i])}" }.joinToString("\n")
                AlertDialog.Builder(this).setTitle("Confirm shares").setMessage(preview)
                    .setNegativeButton("Edit", null).setPositiveButton("Save bill") { _, _ -> save(listOf(bill) + bills) }.show()
            }
        }
        fun redraw() {
            lines.removeAllViews()
            summary.removeAllViews()
            lines.txt(if (items.isEmpty()) "Equal split" else "Receipt items", 17, bold = true)
            if (items.isEmpty()) lines.txt("Add items below to replace the equal split.", 14, muted)
            items.forEachIndexed { index, line ->
                lines.action("${line.name} · ${rupees(line.split().sum())}   /   Remove") {
                    items.removeAt(index)
                    redraw()
                }
            }
            val totals = LongArray(people.size)
            items.ifEmpty { draft.lines }.forEach { line ->
                line.split().forEachIndexed { i, p -> totals[i] += p }
            }
            val diff = draft.total - totals.sum()
            submit.isEnabled = diff == 0L
            submit.alpha = if (diff == 0L) 1f else .5f
            summary.txt(when {
                diff > 0 -> "${rupees(diff)} left to assign"
                diff < 0 -> "${rupees(-diff)} over total"
                else -> "Total matches"
            }, 17, if (diff == 0L) accent else owe, true)
            people.forEachIndexed { i, n -> summary.txt("$n   ·   ${rupees(totals[i])}") }
        }
        fun edit(mode: Mode) {
            if (items.size >= 50) return tell("Limit of 50 lines per bill.")
            val outer = scroller
            val content = page
            fun restore() {
                scroller = outer
                page = content
                back = previous
                setContentView(scroller)
            }
            screen(when (mode) {
                Mode.EACH -> "Item quantities"
                Mode.SHARED -> "Shared item"
                Mode.FIXED -> "Fixed amounts"
            }) { restore() }
            val card = page.card()
            val name = card.field("Item or reason")
            val price = if (mode == Mode.FIXED) null else card.field(
                if (mode == Mode.EACH) "Price per unit (₹)" else "Full item price (₹)", numeric = true)
            val inputs = people.map { person ->
                if (mode == Mode.SHARED) CheckBox(this).apply {
                    text = person
                    isChecked = true
                    setTextColor(ink)
                    minHeight = dp(48)
                    card.attach(this)
                } else card.field(if (mode == Mode.EACH) "$person · quantity" else "$person · ₹", numeric = true)
            }
            page.action("Add to bill", true) {
                validated {
                    val units = inputs.map {
                        if (it is CheckBox) { if (it.isChecked) 1L else 0L }
                        else {
                            val value = (it as EditText).value().ifEmpty { "0" }
                            if (mode == Mode.FIXED) paise(value)
                            else value.toLongOrNull() ?: throw IllegalArgumentException("Enter whole quantities.")
                        }
                    }
                    val line = Line(name.value(), mode, price?.let { paise(it.value()) } ?: 0, units)
                    line.split()
                    items.add(line)
                    restore()
                    redraw()
                }
            }
        }
        tools.txt("Add a line", 17, bold = true)
        tools.action("By quantity") { edit(Mode.EACH) }
        tools.action("Share among selected people") { edit(Mode.SHARED) }
        tools.action("Enter fixed shares") { edit(Mode.FIXED) }
        redraw()
    }
}
