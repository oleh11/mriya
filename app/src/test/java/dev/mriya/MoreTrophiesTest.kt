package dev.mriya

import dev.mriya.data.CountryStamp
import dev.mriya.data.Flight
import dev.mriya.data.LatLon
import dev.mriya.data.PassportData
import dev.mriya.domain.Trophies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class MoreTrophiesTest {
    private val here = LatLon(50.0, 8.0)

    private fun flight(from: String, to: String, date: String, airline: String, km: Double = 1000.0, hours: Long = 2): Flight {
        val depart = LocalDate.parse(date).atTime(10, 0).toEpochSecond(ZoneOffset.UTC)
        return Flight(here, here, depart, depart + hours * 3600, km, fromAirport = from, toAirport = to, airline = airline)
    }

    private fun stamp(iso: String, vararg days: String) = CountryStamp(iso, iso, 0, 0, days.toSet(), emptySet())

    @Test
    fun `habit, airline and time stats`() {
        val flights = listOf(
            flight("FRA", "KBP", "2024-12-31", "LH"),
            flight("KBP", "FRA", "2025-01-05", "PS"),
            flight("FRA", "KBP", "2025-03-01", "lh"),
            flight("KBP", "LWO", "2025-03-01", "PS", km = 470.0),
            flight("LWO", "WAW", "2025-03-01", "LO", hours = 100),
        )
        val stamps = mapOf("UA" to stamp("UA", "2025-03-01"), "PL" to stamp("PL", "2025-03-01"), "DE" to stamp("DE", "2024-12-31"))
        val s = Trophies.stats(PassportData(stamps = stamps, flights = flights)) { "Europe" }
        assertEquals(3, s.airlines)
        assertEquals(3, s.topRouteFlights)
        assertTrue(s.roundTrip)
        assertTrue(s.shortHop)
        assertTrue(s.newYear)
        assertTrue(s.ukraine)
        assertEquals(3, s.bestDayFlights)
        assertEquals(2, s.flightYears)
        assertEquals(3, s.monthsFlown)
        assertEquals(2, s.bestYearCountries)
        assertEquals(8, s.hoursAloft) // the 100 hour timestamp is ignored
        assertEquals(3, s.byContinent["Europe"])
        val ach = Trophies.achievements(s).associateBy { it.id }
        listOf("ukraine", "roundtrip", "short_hop", "new_year", "airlines_3", "route_3", "day_3").forEach {
            assertTrue(it, ach.getValue(it).unlocked)
        }
        assertFalse(ach.getValue("europe_10").unlocked)
    }

    @Test
    fun `an empty passport unlocks nothing`() {
        val all = Trophies.achievements(Trophies.stats(PassportData()) { null })
        assertEquals(0, all.count { it.unlocked })
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }
}
