package com.lishangeleta.rickandmorty.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class CharacterDateFormatterTest {
    @Test fun `dates use a readable calendar format and handle invalid input`() {
        assertEquals("November 4, 2017", formatCreatedDate("2017-11-04T18:48:46.250Z", Locale.US))
        assertEquals("Unknown date", formatCreatedDate("bad-date", Locale.US))
    }
}
