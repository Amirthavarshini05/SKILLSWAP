/*package com.example.skillswap

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

object MLCVUtils {

    fun verifySkillFromImage(
        bitmap: Bitmap,
        targetSkill: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val detectedText = visionText.text

                val isVerified =
                    detectedText.contains(targetSkill, ignoreCase = true) ||
                            detectedText.contains("Certificate", ignoreCase = true) ||
                            detectedText.contains("Completion", ignoreCase = true)

                onResult(isVerified, detectedText)
            }
            .addOnFailureListener {
                onResult(false, "Scanning error")
            }
    }

    fun getSmartRecommendations(
        allSkills: List<Skill>,
        userInterests: List<String>
    ): List<Recommendation> {
        val results = mutableListOf<Recommendation>()

        for (skill in allSkills) {
            var score = 0
            var reason = "Recommended based on your interests."

            for (interest in userInterests) {
                if (skill.skillName.equals(interest, ignoreCase = true)) {
                    score += 90
                    reason = "Top Match: This is one of your primary interests!"
                } else if (skill.skillName.contains(interest, ignoreCase = true)) {
                    score += 60
                    reason = "Related to your interest in $interest."
                } else if (skill.description.contains(interest, ignoreCase = true)) {
                    score += 40
                    reason = "This skill description matches your interest in $interest."
                }
            }

            if (score >= 50) {
                val matchPercent = if (score > 99) 99 else score
                results.add(
                    Recommendation(
                        userName = skill.userName,
                        skillName = skill.skillName,
                        matchScore = "$matchPercent% MATCH",
                        reason = reason
                    )
                )
            }
        }

        if (results.isEmpty()) {
            return listOf(
                Recommendation(
                    "AI Assistant",
                    "Skill Networking",
                    "90% MATCH",
                    "Great for new users!"
                ),
                Recommendation(
                    "System",
                    "Effective Communication",
                    "85% MATCH",
                    "Essential for talent hubs."
                )
            )
        }

        return results
            .sortedByDescending {
                it.matchScore.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
            }
            .take(5)
    }
}*/

package com.example.skillswap

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.math.max

object MLCVUtils {

    data class VerificationResult(
        val isVerified: Boolean,
        val extractedText: String,
        val message: String
    )

    fun verifySkillFromImage(
        bitmap: Bitmap,
        targetSkill: String,
        onResult: (VerificationResult) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val detectedText = visionText.text ?: ""
                val normalizedDetected = normalizeText(detectedText)
                val normalizedSkill = normalizeText(targetSkill)

                if (normalizedSkill.isBlank()) {
                    onResult(
                        VerificationResult(
                            false,
                            detectedText,
                            "Enter skill name before scanning."
                        )
                    )
                    return@addOnSuccessListener
                }

                val proofKeywords = listOf(
                    "certificate",
                    "completion",
                    "course",
                    "training",
                    "workshop",
                    "internship",
                    "project",
                    "bootcamp",
                    "program"
                )

                val hasProofKeyword = proofKeywords.any { normalizedDetected.contains(it) }
                val hasExactSkill = normalizedDetected.contains(normalizedSkill)

                val detectedWords = normalizedDetected
                    .split("\\s+".toRegex())
                    .filter { it.isNotBlank() }

                val hasApproxSkill = detectedWords.any { word ->
                    similarity(word, normalizedSkill) >= 0.75
                }

                val isVerified = (hasExactSkill || hasApproxSkill) && hasProofKeyword

                val message = when {
                    isVerified && hasExactSkill ->
                        "Verified: skill and certificate keywords matched."
                    isVerified && hasApproxSkill ->
                        "Verified: approximate skill match found with proof keywords."
                    !hasProofKeyword && (hasExactSkill || hasApproxSkill) ->
                        "Skill detected, but no certificate/proof keyword found."
                    hasProofKeyword && !(hasExactSkill || hasApproxSkill) ->
                        "Certificate-like text found, but skill name does not match."
                    else ->
                        "Verification failed. Skill or proof keywords not found clearly."
                }

                onResult(
                    VerificationResult(
                        isVerified = isVerified,
                        extractedText = detectedText,
                        message = message
                    )
                )
            }
            .addOnFailureListener {
                onResult(
                    VerificationResult(
                        false,
                        "",
                        "Scanning error"
                    )
                )
            }
    }

    fun getSmartRecommendations(
        allSkills: List<Skill>,
        userInterests: List<String>
    ): List<Recommendation> {
        val results = mutableListOf<Recommendation>()

        for (skill in allSkills) {
            var score = 0
            var reason = "Recommended based on your interests."

            for (interest in userInterests) {
                if (skill.skillName.equals(interest, ignoreCase = true)) {
                    score += 90
                    reason = "Top Match: This is one of your primary interests!"
                } else if (skill.skillName.contains(interest, ignoreCase = true)) {
                    score += 60
                    reason = "Related to your interest in $interest."
                } else if (skill.description.contains(interest, ignoreCase = true)) {
                    score += 40
                    reason = "This skill description matches your interest in $interest."
                }
            }

            if (score >= 50) {
                val matchPercent = if (score > 99) 99 else score
                results.add(
                    Recommendation(
                        userName = skill.userName,
                        skillName = skill.skillName,
                        matchScore = "$matchPercent% MATCH",
                        reason = reason
                    )
                )
            }
        }

        if (results.isEmpty()) {
            return listOf(
                Recommendation(
                    "AI Assistant",
                    "Skill Networking",
                    "90% MATCH",
                    "Great for new users!"
                ),
                Recommendation(
                    "System",
                    "Effective Communication",
                    "85% MATCH",
                    "Essential for talent hubs."
                )
            )
        }

        return results
            .sortedByDescending {
                it.matchScore.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
            }
            .take(5)
    }

    private fun normalizeText(text: String): String {
        return text.lowercase()
            .replace("[^a-z0-9 ]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    private fun similarity(a: String, b: String): Double {
        if (a.isBlank() || b.isBlank()) return 0.0
        val distance = levenshtein(a, b)
        return 1.0 - distance.toDouble() / max(a.length, b.length).toDouble()
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }

        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}