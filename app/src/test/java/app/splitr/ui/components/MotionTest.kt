package app.splitr.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {
    @Test
    fun introEasingReachesTheLastFrame() {
        val curve = splitrBezier(0.08f, 0.72f, 0.12f, 1f)
        assertEquals(0f, curve.transform(0f), 0f)
        assertTrue(curve.transform(0.5f) in 0.5f..1f)
        assertEquals(1f, curve.transform(Math.nextDown(1f)), 0.000001f)
        assertEquals(1f, curve.transform(1f), 0f)
    }

    @Test
    fun bounceRetainsItsOvershoot() {
        assertTrue(EaseBounce.transform(0.7f) > 1f)
    }
}
