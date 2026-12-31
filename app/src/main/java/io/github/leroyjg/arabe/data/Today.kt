package io.github.leroyjg.arabe.data

import io.github.leroyjg.arabe.engine.LearnerDay
import java.time.LocalDate
import java.time.LocalDateTime

/** La date du jour de l'élève : jusqu'à 3 h du matin, c'est encore la veille ([LearnerDay]). Ne pas appeler `LocalDate.now()` ailleurs. */
fun learnerToday(now: LocalDateTime = LocalDateTime.now()): LocalDate =
    LocalDate.ofEpochDay(LearnerDay.of(now.toLocalDate().toEpochDay(), now.hour))
