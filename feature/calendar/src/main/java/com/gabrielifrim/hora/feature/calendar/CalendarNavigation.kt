package com.gabrielifrim.hora.feature.calendar

import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Vue et jour de référence de l'agenda, avec le chemin des ouvertures (mois → jour,
 * année → mois → jour) que le geste Retour remonte. Choisir une vue dans la barre est un
 * choix, pas une ouverture : il efface le chemin.
 */
class CalendarNavigation(initial: CalendarMode, today: LocalDate) {
    private val _mode = MutableStateFlow(initial)
    private val _anchor = MutableStateFlow(today)
    private val _trail = MutableStateFlow<List<Pair<CalendarMode, LocalDate>>>(emptyList())

    val mode: StateFlow<CalendarMode> = _mode.asStateFlow()
    val anchor: StateFlow<LocalDate> = _anchor.asStateFlow()
    val trail: StateFlow<List<Pair<CalendarMode, LocalDate>>> = _trail.asStateFlow()

    /** Ouvre [day] dans la vue [to] ; [shown] est la période affichée, celle où Retour reviendra. */
    fun open(to: CalendarMode, day: LocalDate, shown: LocalDate) {
        _trail.value = _trail.value + (_mode.value to shown)
        _anchor.value = day
        _mode.value = to
    }

    /** Remonte d'une ouverture ; faux s'il n'y en a pas. */
    fun up(): Boolean {
        val last = _trail.value.lastOrNull() ?: return false
        _trail.value = _trail.value.dropLast(1)
        _anchor.value = last.second
        _mode.value = last.first
        return true
    }

    fun choose(mode: CalendarMode, anchor: LocalDate) {
        _trail.value = emptyList()
        _anchor.value = anchor
        _mode.value = mode
    }

    /** Déplace le jour de référence (bouton « Aujourd'hui ») sans toucher au chemin. */
    fun goTo(day: LocalDate) {
        _anchor.value = day
    }
}
