package dev.mriya.domain

/** The year chips on the Passport and Stats tabs. */
object YearFilter {
    const val DEFAULT = -1
    const val ALL_TIME = 0

    /**
     * The year to show for [choice]; null means all time. Until the user picks one it is [currentYear],
     * or the newest past year if nothing is recorded this year: upcoming bookings must not take over.
     */
    fun selected(choice: Int, years: Collection<Int>, currentYear: Int): Int? = when {
        choice == ALL_TIME -> null
        choice in years -> choice
        else -> years.filter { it <= currentYear }.maxOrNull() ?: years.minOrNull()
    }
}
