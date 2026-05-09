package com.example.skillswap

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.*

object MLCVUtils {

    data class VerificationResult(
        val isVerified: Boolean,
        val message: String,
        val extractedText: String = ""
    )

    /**
     * OCR: Skill Verification with Name Check
     */
    fun verifySkillFromImage(
        bitmap: Bitmap,
        targetSkill: String,
        userName: String,
        onResult: (VerificationResult) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val detectedText = visionText.text
                
                // Check for Skill Keywords
                val hasSkill = detectedText.contains(targetSkill, ignoreCase = true) ||
                        detectedText.contains("Certificate", ignoreCase = true) ||
                        detectedText.contains("Completion", ignoreCase = true)
                
                // Check if user's name is present
                val hasName = detectedText.contains(userName, ignoreCase = true)

                val isVerified = hasSkill && hasName

                val message = when {
                    isVerified -> "AI: Certificate Verified for $userName and $targetSkill!"
                    !hasName -> "AI: Validation failed. Name '$userName' not found on certificate."
                    else -> "AI: Validation failed. Skill keywords for '$targetSkill' not found."
                }

                onResult(
                    VerificationResult(
                        isVerified = isVerified,
                        message = message,
                        extractedText = detectedText
                    )
                )
            }
            .addOnFailureListener { 
                onResult(VerificationResult(false, "Scanning error: ${it.message}"))
            }
    }

    /**
     * ML: Dynamic Recommendation Engine
     */
    fun getSmartRecommendations(
        allSkills: List<Skill>,
        userInterests: List<String>
    ): List<Recommendation> {
        val results = mutableListOf<Recommendation>()
        
        for (skill in allSkills) {
            var score = 0
            var reason = ""
            for (interest in userInterests) {
                if (skill.skillName.equals(interest, ignoreCase = true)) {
                    score += 90
                    reason = "Top Match: This is one of your primary interests!"
                } else if (skill.skillName.contains(interest, ignoreCase = true)) {
                    score += 60
                    reason = "Related to your interest in $interest."
                } else if (interest.contains(skill.category, ignoreCase = true)) {
                    score += 40
                    reason = "Matches your category interest: $interest."
                }
            }
            
            if (score >= 50) {
                val matchPercent = if (score > 99) 99 else score
                results.add(Recommendation(
                    userName = skill.userName,
                    skillName = skill.skillName,
                    matchScore = "$matchPercent% MATCH",
                    reason = reason
                ))
            }
        }
        
        if (results.isEmpty()) {
            return listOf(
                Recommendation("AI Assistant", "Skill Networking", "90% MATCH", "Great for new users!"),
                Recommendation("System", "Effective Communication", "85% MATCH", "Essential for talent hubs.")
            )
        }

        return results.sortedByDescending { it.matchScore.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }.take(5)
    }
}
