package app.splitr.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FooterGapTest {
    @Test fun aShortPagePushesTheFooterUnderTheFirstScreen() = assertEquals(700, footerGap(fold = 2500, content = 1800))
    @Test fun aLongPageAddsNothing() {
        assertEquals(0, footerGap(fold = 2500, content = 2500))
        assertEquals(0, footerGap(fold = 2500, content = 9000))
    }
}
