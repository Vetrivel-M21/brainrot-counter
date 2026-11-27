package com.brainrotcounter.app

import com.brainrotcounter.app.domain.BrainState
import org.junit.Assert.assertEquals
import org.junit.Test

class BrainStateTest {

    @Test
    fun `fromCount maps boundaries correctly to BrainState`() {
        // Fresh: 0..49
        assertEquals(BrainState.FRESH, BrainState.fromCount(0))
        assertEquals(BrainState.FRESH, BrainState.fromCount(25))
        assertEquals(BrainState.FRESH, BrainState.fromCount(49))

        // Tired: 50..149
        assertEquals(BrainState.TIRED, BrainState.fromCount(50))
        assertEquals(BrainState.TIRED, BrainState.fromCount(100))
        assertEquals(BrainState.TIRED, BrainState.fromCount(149))

        // Foggy: 150..299
        assertEquals(BrainState.FOGGY, BrainState.fromCount(150))
        assertEquals(BrainState.FOGGY, BrainState.fromCount(200))
        assertEquals(BrainState.FOGGY, BrainState.fromCount(299))

        // Rotten: 300..499
        assertEquals(BrainState.ROTTEN, BrainState.fromCount(300))
        assertEquals(BrainState.ROTTEN, BrainState.fromCount(400))
        assertEquals(BrainState.ROTTEN, BrainState.fromCount(499))

        // Zombie: 500+
        assertEquals(BrainState.ZOMBIE, BrainState.fromCount(500))
        assertEquals(BrainState.ZOMBIE, BrainState.fromCount(999))
    }

    @Test
    fun `nextMilestone calculates milestone thresholds properly`() {
        assertEquals(50, BrainState.nextMilestone(10))
        assertEquals(100, BrainState.nextMilestone(60))
        assertEquals(150, BrainState.nextMilestone(110))
        assertEquals(300, BrainState.nextMilestone(200))
        assertEquals(500, BrainState.nextMilestone(350))
        assertEquals(650, BrainState.nextMilestone(550))
    }
}

