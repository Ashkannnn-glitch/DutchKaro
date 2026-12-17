package app.dutchkaro.ledger

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private val decimal = Regex("""[0-9]{1,7}(\.[0-9]{1,2})?""")
fun paise(input: String): Long {
    val value = input.trim()
    require(decimal.matches(value)) { "Use rupees with up to two decimal places." }
    return BigDecimal(value).movePointRight(2).longValueExact()
}

fun rupees(p: Long): String = "₹" + NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).apply {
    minimumFractionDigits = if (p % 100 == 0L) 0 else 2
    maximumFractionDigits = 2
}.format(BigDecimal.valueOf(p, 2))

enum class Mode { EACH, SHARED, FIXED }

// EACH uses counts, SHARED uses 1 for included people, FIXED uses exact paise.
data class Line(val name: String, val mode: Mode, val price: Long, val units: List<Long>) {
    fun split(): List<Long> {
        require(name.isNotBlank() && name.length <= 60) { "Give each item a name." }
        require(price in 0..999999999L && units.all { it in 0..999999999L })
        val result = when (mode) {
            Mode.EACH -> {
                require(units.all { it <= 999 }) { "Use whole quantities from 0 to 999." }
                units.map { price * it }
            }
            Mode.FIXED -> units
            Mode.SHARED -> {
                require(units.all { it <= 1 })
                val count = units.count { it == 1L }
                require(count > 0) { "Select at least one person for $name." }
                var remainder = price % count
                units.map { if (it == 0L) 0L else price / count + if (remainder-- > 0) 1 else 0 }
            }
        }
        require(result.sum() > 0) { "Assign a positive amount for $name." }
        return result
    }
}

data class Share(val friend: String, val collect: Boolean, val amount: Long)
data class Bill(
    val title: String, val date: LocalDate, val total: Long, val people: List<String>,
    val payer: Int, val lines: List<Line>, val note: String = ""
) {
    init {
        require(title.isNotBlank() && title.length <= 60) { "Enter a shop or reason." }
        require(people.size in 1..12 && people.first() == "You" && payer in people.indices)
        require(people.all { it.isNotBlank() && it.length <= 28 && it == it.trim() } &&
            people.map { it.lowercase() }.distinct().size == people.size) {
            "Give each person a distinct name. You are already included."
        }
        require(total in 1..999999999L && note.length <= 160)
        require(lines.size in 1..50 && lines.all { it.units.size == people.size })
    }
    val shares = LongArray(people.size).also { amounts ->
        lines.forEach { item -> item.split().forEachIndexed { i, p -> amounts[i] += p } }
        val difference = total - amounts.sum()
        require(difference == 0L) {
            if (difference > 0) "${rupees(difference)} left to assign."
            else "${rupees(-difference)} over the receipt total."
        }
    }.toList()

    fun debts(): List<Share> {
        val indexes = if (payer == 0) people.indices.drop(1) else listOf(payer)
        return indexes.map { i -> Share(people[i], payer == 0, shares[if (payer == 0) i else 0]) }
            .filter { it.amount > 0 }
    }
}

fun sampleBills(): List<Bill> {
    val four = listOf("You", "Rahul", "Aditya", "Rohan")
    return listOf(
        Bill("Spice Garden", LocalDate.now(), 160000, four, 0,
            listOf(Line("Dinner", Mode.SHARED, 160000, List(4) { 1L }))),
        Bill("Fresh Market", LocalDate.now().minusDays(1), 72500, four, 0, listOf(
            Line("Chips", Mode.EACH, 2000, listOf(1, 2, 1, 1)),
            Line("Cola", Mode.EACH, 3500, listOf(1, 2, 1, 1)),
            Line("Staples", Mode.SHARED, 45000, List(4) { 1L })
        )),
        Bill("Cab home", LocalDate.now().minusDays(2), 30000, listOf("You", "Priya"), 1,
            listOf(Line("Cab fare", Mode.SHARED, 30000, listOf(1, 1))))
    )
}
