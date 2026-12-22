package com.brainrotcounter.app.domain

import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.RestrictionMode

data class UsageSnapshot(
    val displayCount: Int,
    val activeLimit: Int,
    val brainState: BrainState,
    val isNearLimit: Boolean,
    val isLimitReached: Boolean,
    val isSoftBlocked: Boolean
)

/**
 * Single source of truth for limit evaluation, soft-block enforcement, and BrainState calculation.
 *
 * - LimitMode.SHARED  -> evaluates TOTAL daily count vs shared limit
 * - LimitMode.PER_APP -> evaluates CURRENT APP count vs that app's limit
 */
object LimitUsagePolicy {

    fun evaluate(
        limitMode: LimitMode,
        restrictionMode: RestrictionMode,
        appCount: Int,
        totalCount: Int,
        sharedLimit: Int,
        perAppLimit: Int
    ): UsageSnapshot {
        val displayCount = if (limitMode == LimitMode.PER_APP) {
            appCount.coerceAtLeast(0)
        } else {
            totalCount.coerceAtLeast(0)
        }
        val activeLimit = if (limitMode == LimitMode.PER_APP) {
            perAppLimit
        } else {
            sharedLimit
        }

        val brainState = BrainState.fromUsage(displayCount, activeLimit)
        val warningThreshold = if (activeLimit > 0) (activeLimit * 0.8f).toInt().coerceAtLeast(1) else Int.MAX_VALUE
        val isLimitReached = activeLimit > 0 && displayCount >= activeLimit
        val isNearLimit = activeLimit > 0 && displayCount in warningThreshold until activeLimit
        val isSoftBlocked = restrictionMode == RestrictionMode.SOFT_BLOCK && isLimitReached

        return UsageSnapshot(
            displayCount = displayCount,
            activeLimit = activeLimit,
            brainState = brainState,
            isNearLimit = isNearLimit,
            isLimitReached = isLimitReached,
            isSoftBlocked = isSoftBlocked
        )
    }

    fun shouldSoftBlock(
        limitMode: LimitMode,
        restrictionMode: RestrictionMode,
        appCount: Int,
        totalCount: Int,
        sharedLimit: Int,
        perAppLimit: Int
    ): Boolean {
        return evaluate(
            limitMode = limitMode,
            restrictionMode = restrictionMode,
            appCount = appCount,
            totalCount = totalCount,
            sharedLimit = sharedLimit,
            perAppLimit = perAppLimit
        ).isSoftBlocked
    }
}

