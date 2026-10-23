
package com.anirudh.sdk_application

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object IndiaGmpClock {

    private val indiaZone = ZoneId.of("Asia/Kolkata")

    private val timeFormatter =
        DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH)

    private val headerFormatter =
        DateTimeFormatter.ofPattern(
            "dd MMM yyyy   HH:mm",
            Locale.ENGLISH
        )

    /**
     * Returns HH:mm:ss:FF.
     * At 25 fps, FF ranges from 00 to 24.
     */
    fun currentTimecode(frameRate: Int = 25): String {
        require(frameRate in 1..1000) {
            "Frame rate must be between 1 and 1000."
        }

        val now = Instant.now().atZone(indiaZone)
        val time = now.format(timeFormatter)

        val frame = (
                now.nano.toLong() * frameRate / 1_000_000_000L
                ).toInt()

        return "$time:${frame.toString().padStart(2, '0')}"
    }

    fun currentTime(): String {
        return Instant.now()
            .atZone(indiaZone)
            .format(timeFormatter)
    }

    fun currentDate(): String {
        return Instant.now()
            .atZone(indiaZone)
            .format(
                DateTimeFormatter.ofPattern(
                    "dd MMM yyyy",
                    Locale.ENGLISH
                )
            )
    }

    fun currentHeaderDateTime(): String {
        return Instant.now()
            .atZone(indiaZone)
            .format(headerFormatter)
    }
}
