// SPDX-License-Identifier: GPL-2.0-only
// SCARY Web · Powered by SCARY · https://github.com/diamondrubinny/Scary · Copyright (C) 2026 diamondrubinny

package io.github.diamondrubinny.scary.web

/**
 * Links other apps may open this app with: a film's, a series' or an episode's page, by its IMDb id. SCARY for
 * Android TV sends them from "Watch in Stremio" (github.com/diamondrubinny/Scary, core/links/Links.kt): Stremio's own
 * paths under this app's own scheme, so the app never claims Stremio's links when both are on the device.
 *
 *     scaryweb:///detail/movie/tt0081505/tt0081505
 *     scaryweb:///detail/series/tt6763664
 *     scaryweb:///detail/series/tt6763664/tt6763664:1:2
 *
 * Any app on the device can send such a link, so it is read as untrusted text: only these three shapes are taken,
 * and the page's address is built here from the ids, never copied from the link.
 */
object DeepLinks {
    const val SCHEME = "scaryweb"

    private const val MAX_CHARS = 100
    private const val ID = "tt\\d{7,8}"

    /** The host is empty ("scaryweb:///detail/…"); a link written without it ("scaryweb:/detail/…") is the same link. */
    private const val START = "^$SCHEME:(?://)?/detail/"

    private val movie = Regex("$START" + "movie/($ID)/($ID)$")
    private val series = Regex("$START" + "series/($ID)$")
    private val episode = Regex("$START" + "series/($ID)/($ID):(\\d{1,2}):(\\d{1,3})$")

    /**
     * The page [link] asks for, as the web app's own route ("/detail/movie/tt0081505/tt0081505"), or null when the
     * link is not one of this app's.
     */
    fun pageOf(link: String?): String? {
        if (link == null || link.length > MAX_CHARS) return null
        movie.matchEntire(link)?.destructured?.let { (id, video) ->
            return if (id == video) "/detail/movie/$id/$id" else null
        }
        series.matchEntire(link)?.destructured?.let { (id) ->
            return "/detail/series/$id"
        }
        episode.matchEntire(link)?.destructured?.let { (id, ofSeries, season, number) ->
            // The video's id goes into the route the way the web app writes it itself: encoded.
            return if (id == ofSeries) "/detail/series/$id/$id%3A$season%3A$number" else null
        }
        return null
    }
}
