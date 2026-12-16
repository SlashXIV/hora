package com.gabrielifrim.hora.feature.calendar

import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import org.junit.Test

class CalendarNavigationTest {
    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun retourDuJourRevientAuMoisRegarde() {
        val nav = CalendarNavigation(CalendarMode.MONTH, today)
        // Mois de janvier affiché après un glissement, puis le 17 ouvert.
        nav.open(CalendarMode.DAY, LocalDate.of(2027, 1, 17), shown = LocalDate.of(2027, 1, 1))
        assertThat(nav.mode.value).isEqualTo(CalendarMode.DAY)

        assertThat(nav.up()).isTrue()
        assertThat(nav.mode.value).isEqualTo(CalendarMode.MONTH)
        assertThat(nav.anchor.value).isEqualTo(LocalDate.of(2027, 1, 1))
        assertThat(nav.up()).isFalse()
    }

    @Test
    fun anneeMoisJourSeRemontePasAPas() {
        val nav = CalendarNavigation(CalendarMode.YEAR, today)
        nav.open(CalendarMode.MONTH, LocalDate.of(2026, 3, 1), shown = LocalDate.of(2026, 1, 1))
        nav.open(CalendarMode.DAY, LocalDate.of(2026, 3, 17), shown = LocalDate.of(2026, 3, 1))

        nav.up()
        assertThat(nav.mode.value).isEqualTo(CalendarMode.MONTH)
        assertThat(nav.anchor.value).isEqualTo(LocalDate.of(2026, 3, 1))
        nav.up()
        assertThat(nav.mode.value).isEqualTo(CalendarMode.YEAR)
        assertThat(nav.trail.value).isEmpty()
    }

    @Test
    fun choisirUneVueEffaceLeChemin() {
        val nav = CalendarNavigation(CalendarMode.MONTH, today)
        nav.open(CalendarMode.DAY, today, shown = today.withDayOfMonth(1))
        nav.choose(CalendarMode.WEEK, today)
        assertThat(nav.trail.value).isEmpty()
        assertThat(nav.up()).isFalse()
        assertThat(nav.mode.value).isEqualTo(CalendarMode.WEEK)
    }
}
