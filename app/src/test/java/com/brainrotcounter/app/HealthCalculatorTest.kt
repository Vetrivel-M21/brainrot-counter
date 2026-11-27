package com.brainrotcounter.app

import com.brainrotcounter.app.domain.HealthCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthCalculatorTest {

    @Test
    fun `zero or negative count returns 100 percent health`() {
        assertEquals(100, HealthCalculator.calculateHealth(0))
        assertEquals(100, HealthCalculator.calculateHealth(-5))
    }

    @Test
    fun `fresh range transitions smoothly from 100 to 80 percent`() {
        assertEquals(100, HealthCalculator.calculateHealth(0))
        assertEquals(90, HealthCalculator.calculateHealth(25))
        assertEquals(80, HealthCalculator.calculateHealth(50))
    }

    @Test
    fun `tired range transitions smoothly from 80 to 50 percent`() {
        assertEquals(80, HealthCalculator.calculateHealth(50))
        assertEquals(65, HealthCalculator.calculateHealth(100))
        assertEquals(50, HealthCalculator.calculateHealth(150))
    }

    @Test
    fun `foggy range transitions smoothly from 50 to 25 percent`() {
        assertEquals(50, HealthCalculator.calculateHealth(150))
        assertEquals(37, HealthCalculator.calculateHealth(225))
        assertEquals(25, HealthCalculator.calculateHealth(300))
    }

    @Test
    fun `rotten range transitions smoothly from 25 to 5 percent`() {
        assertEquals(25, HealthCalculator.calculateHealth(300))
        assertEquals(15, HealthCalculator.calculateHealth(400))
        assertEquals(5, HealthCalculator.calculateHealth(499))
    }

    @Test
    fun `zombie range at 500 or above stays at 0 percent`() {
        assertEquals(0, HealthCalculator.calculateHealth(500))
        assertEquals(0, HealthCalculator.calculateHealth(650))
        assertEquals(0, HealthCalculator.calculateHealth(1000))
    }
}

