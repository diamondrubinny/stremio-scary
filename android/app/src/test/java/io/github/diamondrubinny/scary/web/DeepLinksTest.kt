// SPDX-License-Identifier: GPL-2.0-only
// SCARY Web · Powered by SCARY · https://github.com/diamondrubinny/Scary · Copyright (C) 2026 diamondrubinny

package io.github.diamondrubinny.scary.web

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinksTest {
    @Test
    fun `a film's link opens the film's page`() {
        assertEquals("/detail/movie/tt0081505/tt0081505", DeepLinks.pageOf("scaryweb:///detail/movie/tt0081505/tt0081505"))
        assertEquals("/detail/movie/tt10548174/tt10548174", DeepLinks.pageOf("scaryweb:///detail/movie/tt10548174/tt10548174"))
    }

    @Test
    fun `a series' link opens the series, and an episode's link the episode`() {
        assertEquals("/detail/series/tt6763664", DeepLinks.pageOf("scaryweb:///detail/series/tt6763664"))
        assertEquals("/detail/series/tt6763664/tt6763664%3A1%3A2", DeepLinks.pageOf("scaryweb:///detail/series/tt6763664/tt6763664:1:2"))
        assertEquals("/detail/series/tt6763664/tt6763664%3A12%3A104", DeepLinks.pageOf("scaryweb:///detail/series/tt6763664/tt6763664:12:104"))
    }

    @Test
    fun `the short form without the empty host is the same link`() {
        assertEquals("/detail/series/tt6763664", DeepLinks.pageOf("scaryweb:/detail/series/tt6763664"))
    }

    @Test
    fun `nothing else is a page`() {
        val refused = listOf(
            null,
            "",
            "scaryweb:///",
            "scaryweb:///settings",
            "scaryweb:///player/abc",
            "scaryweb:///detail/movie/tt0081505",
            // A film's two ids are the same film.
            "scaryweb:///detail/movie/tt0081505/tt0000001",
            // An episode belongs to its series.
            "scaryweb:///detail/series/tt6763664/tt0000001:1:2",
            "scaryweb:///detail/series/tt6763664/tt6763664:1",
            "scaryweb:///detail/series/tt6763664/tt6763664:1:2:3",
            "scaryweb:///detail/movie/tt6763664/tt6763664:1:2",
            "scaryweb:///detail/channel/tt0081505/tt0081505",
            "scaryweb:///detail/movie/tt123/tt123",
            "scaryweb:///detail/movie/tt0081505/tt0081505/",
            "scaryweb:///detail/movie/tt0081505/tt0081505?x=1",
            "scaryweb:///detail/movie/tt0081505/tt0081505#/settings",
            "scaryweb:///detail/movie/../settings",
            "scaryweb:///detail/series/tt6763664%2F..%2Fsettings",
            "scaryweb://example.org/detail/series/tt6763664",
            "SCARYWEB:///detail/series/tt6763664",
            "stremio:///detail/series/tt6763664",
            "https://appassets.androidplatform.net/index.html#/detail/series/tt6763664",
            "javascript:alert(1)",
            "scaryweb:///detail/series/tt6763664\n",
            " scaryweb:///detail/series/tt6763664",
        )
        for (link in refused) assertNull(link, DeepLinks.pageOf(link))
    }

    @Test
    fun `a very long link is not read at all`() {
        assertNull(DeepLinks.pageOf("scaryweb:///detail/series/tt6763664" + "0".repeat(5000)))
    }
}
