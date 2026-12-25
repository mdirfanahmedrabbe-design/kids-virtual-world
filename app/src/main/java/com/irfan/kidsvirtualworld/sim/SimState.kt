package com.irfan.kidsvirtualworld.sim

import com.irfan.kidsvirtualworld.story.StepGenerator

object StepStatus {
    /** Today's step is unlocked and playable. */
    const val TODAY = "TODAY"

    /** A missed day that was finished automatically on a later launch. */
    const val AUTO_DONE = "AUTO_DONE"

    /** Finished by watching it live, or finished by rendering its movie. */
    const val DONE = "DONE"

    /** A missed day when catch-up is switched off. The step is stored, nothing is lost. */
    const val MISSED = "MISSED"
}

data class StepRecord(
    val day: Int = 0,
    val date: String = "",             // yyyy-MM-dd: the day this step belongs to
    val titleBn: String = "",
    val titleEn: String = "",
    val durationSec: Int = 0,
    val sceneCount: Int = 0,
    val status: String = StepStatus.TODAY,
    val completedDate: String = "",    // yyyy-MM-dd: when it was finished
    val auto: Boolean = false,
    val movieReady: Boolean = false,
    val movieBytes: Long = 0,
    val exported: Boolean = false
) {
    val isFinished: Boolean get() = status == StepStatus.DONE || status == StepStatus.AUTO_DONE
    val needsMovie: Boolean get() = isFinished && !movieReady
}

data class Settings(
    val voiceOn: Boolean = true,
    val speed: Float = 1.0f,
    val catchUpOn: Boolean = true
)

data class SimState(
    val installDate: String = "",      // yyyy-MM-dd
    val lastProcessedDay: Int = 0,
    val totalDays: Int = StepGenerator.TOTAL_STEPS,
    val records: List<StepRecord> = emptyList(),
    val settings: Settings = Settings(),
    val version: Int = 1
) {
    fun record(day: Int): StepRecord? = records.firstOrNull { it.day == day }

    /** Replaces the record of the same day or appends it. Never creates a second record for a day. */
    fun withRecord(rec: StepRecord): SimState {
        val existing = records.indexOfFirst { it.day == rec.day }
        val list = records.toMutableList()
        if (existing >= 0) list[existing] = rec else list.add(rec)
        return copy(records = list.sortedBy { it.day })
    }

    /** Removes duplicate days (keeps the most complete record) and sorts by day. */
    fun normalized(): SimState {
        val best = LinkedHashMap<Int, StepRecord>()
        for (r in records) {
            val old = best[r.day]
            if (old == null || progressScore(r) > progressScore(old)) best[r.day] = r
        }
        return copy(records = best.values.sortedBy { it.day })
    }

    val finishedCount: Int get() = records.count { it.isFinished }
    val autoDoneCount: Int get() = records.count { it.status == StepStatus.AUTO_DONE }
    val missedCount: Int get() = records.count { it.status == StepStatus.MISSED }
    val pendingMovieCount: Int get() = records.count { it.needsMovie }

    private fun progressScore(r: StepRecord): Int =
        (if (r.isFinished) 4 else 0) + (if (r.movieReady) 2 else 0) + (if (r.status == StepStatus.DONE) 1 else 0)
}
