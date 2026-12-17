package app.dutchkaro.ledger

import org.junit.Test
import org.junit.Assert.*

class LedgerTest {
    @Test fun dinner() {
        val b = sampleBills()[0]
        assertEquals(40000L, b.shares[0])
        assertEquals(120000L, b.debts().sumOf { it.amount })
    }
    @Test fun groceries() {
        val b = sampleBills()[1]
        assertEquals(listOf(16750L,22250L,16750L,16750L), b.shares)
        assertEquals(55750L, b.debts().sumOf { it.amount })
    }
    @Test fun perFriendHistory() {
        val entries = sampleBills().flatMap { it.debts() }
        assertEquals(62250L, entries.filter { it.friend == "Rahul" }.sumOf { it.amount })
        assertEquals(15000L, entries.filterNot { it.collect }.sumOf { it.amount })
    }
    @Test fun personalExpense() {
        val b = sampleBills()[0].copy(people = listOf("You"),
            lines = listOf(Line("Lunch", Mode.FIXED, 0, listOf(160000))))
        assertTrue(b.debts().isEmpty())
    }
    @Test fun countsAndFixedShares() {
        val b = sampleBills()[2].copy(total = 10200, lines = listOf(
            Line("Cans", Mode.EACH, 2000, listOf(1, 2)),
            Line("Delivery", Mode.SHARED, 1001, listOf(1, 1)),
            Line("Other", Mode.FIXED, 0, listOf(1000, 2199))))
        assertEquals(Share("Priya", false, 3501), b.debts().single())
    }
    @Test fun noLeakedPaise() {
        for (n in 2..12) for (price in listOf(1L, 50L, 999L, 123456789L)) {
            val v = Line("Rice", Mode.SHARED, price, List(n) { if (it == 0) 0L else 1L }).split()
            assertEquals(0L, v[0])
            assertEquals(price, v.sum())
        }
    }
    @Test fun invalidTotalsAndNames() {
        val b = sampleBills()[2]
        assertThrows(IllegalArgumentException::class.java) { b.copy(total = b.total + 1) }
        assertThrows(IllegalArgumentException::class.java) { b.copy(people = listOf("You","you")) }
        assertThrows(IllegalArgumentException::class.java) { Line("Rice", Mode.SHARED, 10, listOf(0,0)).split() }
    }
    @Test fun exactMoney() {
        assertEquals(72501L, paise("725.01"))
        listOf("1.001","-5","3e2","NaN","").forEach { bad ->
            assertThrows(IllegalArgumentException::class.java) { paise(bad) }
        }
    }
}
