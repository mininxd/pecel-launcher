/*
 * Copyright 2026 mininxd
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.mininxd.pecellauncher.search.algorithms

/** Small edit-distance based similarity score used for typo tolerant app search. */
object FuzzyRatio {

    /** Returns a similarity between 0 and 100, where 100 means the strings are equal. */
    @JvmStatic
    fun ratio(a: String, b: String): Int {
        if (a.isEmpty() && b.isEmpty()) return 100
        val total = a.length + b.length
        if (total == 0) return 100
        val distance = editDistance(a, b)
        return (100 * (total - distance) / total).coerceIn(0, 100)
    }

    /** Best of the whole string ratio and the best word ratio. */
    @JvmStatic
    fun bestRatio(text: String, query: String): Int {
        val words = text.split(' ', '-', '_', '.').filter { it.isNotEmpty() }
        val wordScore = words.maxOfOrNull { ratio(it, query) } ?: 0
        return maxOf(ratio(text, query), wordScore)
    }

    // Levenshtein distance where a substitution costs 2 (a delete plus an insert).
    private fun editDistance(a: String, b: String): Int {
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 2
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[b.length]
    }
}
