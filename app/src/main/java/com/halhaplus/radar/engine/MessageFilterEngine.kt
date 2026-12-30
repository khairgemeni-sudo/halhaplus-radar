package com.halhaplus.radar.engine

import com.halhaplus.radar.data.local.entity.RuleEntity

data class FilterMatch(
    val rule: RuleEntity,
    val matchedKeyword: String
)

class MessageFilterEngine {

    fun findMatches(message: IncomingMessage, enabledRules: List<RuleEntity>): List<FilterMatch> {
        val normalizedText = ArabicTextNormalizer.normalize(message.messageText)
        if (normalizedText.isEmpty()) return emptyList()

        val normalizedGroup = ArabicTextNormalizer.normalize(message.groupName)
        val matches = mutableListOf<FilterMatch>()

        for (rule in enabledRules) {
            if (!rule.isEnabled) continue
            if (!matchesTargetApp(message.appPackage, rule)) continue
            if (!matchesGroupFilters(normalizedGroup, rule)) continue
            if (matchesNegativeKeywords(normalizedText, rule)) continue

            val matchedKeyword = findMatchedPositiveKeyword(normalizedText, rule)
            if (matchedKeyword != null) {
                matches.add(FilterMatch(rule = rule, matchedKeyword = matchedKeyword))
            }
        }

        return matches
    }

    private fun matchesTargetApp(appPackage: String, rule: RuleEntity): Boolean {
        val isWa = TargetPackages.isWhatsApp(appPackage)
        val isTg = TargetPackages.isTelegram(appPackage)
        return (isWa && rule.targetWhatsApp) || (isTg && rule.targetTelegram)
    }

    private fun matchesGroupFilters(normalizedGroup: String, rule: RuleEntity): Boolean {
        val excludedGroups = ArabicTextNormalizer.splitTerms(rule.excludedGroups)
            .map { ArabicTextNormalizer.normalize(it) }
            .filter { it.isNotEmpty() }

        if (excludedGroups.any { excluded -> normalizedGroup.contains(excluded) }) {
            return false
        }

        val includedGroups = ArabicTextNormalizer.splitTerms(rule.includedGroups)
            .map { ArabicTextNormalizer.normalize(it) }
            .filter { it.isNotEmpty() }

        if (includedGroups.isEmpty()) {
            return true
        }

        return includedGroups.any { included -> normalizedGroup.contains(included) }
    }

    private fun matchesNegativeKeywords(normalizedText: String, rule: RuleEntity): Boolean {
        val negativeKeywords = ArabicTextNormalizer.splitTerms(rule.negativeKeywords)
            .map { ArabicTextNormalizer.normalize(it) }
            .filter { it.isNotEmpty() }

        return negativeKeywords.any { neg -> normalizedText.contains(neg) }
    }

    private fun findMatchedPositiveKeyword(normalizedText: String, rule: RuleEntity): String? {
        val positiveTerms = ArabicTextNormalizer.splitTerms(rule.positiveKeywords)
        for (rawKeyword in positiveTerms) {
            val normalizedKeyword = ArabicTextNormalizer.normalize(rawKeyword)
            if (normalizedKeyword.isNotEmpty() && normalizedText.contains(normalizedKeyword)) {
                return rawKeyword
            }
        }
        return null
    }
}
