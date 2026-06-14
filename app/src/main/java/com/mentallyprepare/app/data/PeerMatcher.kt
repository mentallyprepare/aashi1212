package com.mentallyprepare.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

object PeerMatcher {

    data class MatchStep(
        val phase: String,
        val progress: Float,
        val details: String
    )

    private val simulationPhases = listOf(
        MatchStep(
            phase = "Finding your person",
            progress = 0.5f,
            details = "This is a prototype; in the real app, matching takes up to 24 hours."
        ),
        MatchStep(
            phase = "Finding your person",
            progress = 1.0f,
            details = "This is a prototype; in the real app, matching takes up to 24 hours."
        )
    )

    fun simulateMatchingFlow(): Flow<MatchStep> = flow {
        for (step in simulationPhases) {
            emit(step)
            delay(1500L)
        }
    }

    fun simulateCompanionResponse(day: Int, userMood: String, partnerArchetype: String): String {
        val generalPreamble = when (userMood) {
            "Silent Calm" -> "Reading your peaceful thoughts tonight brought a wave of quiet over my own desk."
            "Overwhelmed" -> "I hear how heavy things sound for you today. Honestly, please take a slow breath. You are not holding this alone."
            "Seeking Connection" -> "We are looking for the exact same resonance. It's crazy how we write to mirrors of ourselves."
            else -> "Your notes today made me stop and gaze out of my hostel balcony. The city feels so vast, yet incredibly quiet."
        }

        val body = when (day) {
            1 -> "I hide a lot of things too. Being labeled 'the stable one' in my group makes me feel like I can never share when I am cracking."
            2 -> "My midnight thought is whether anyone would remember the quiet things I do if I just stopped organizing everyone's schedules. It's a scary question."
            3 -> "I completely understand the academic exhaustion. The pressure to get these high grade packages feels like a continuous tide drowning my energy. St. Xavier's isn't easy."
            4 -> "Sometimes getting through a bad day without completely checking out is a massive victory, even if we can't post about it."
            else -> "I wanted to share that today made me deeply reflective. Your stark honesty gives me so much reassurance to keep writing."
        }

        val closure = " - Signed, your anonymous $partnerArchetype companion"
        return "$generalPreamble $body$closure"
    }
}
