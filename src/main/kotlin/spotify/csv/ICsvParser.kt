package spotify.csv

import java.io.BufferedReader

/**
 * Contract for parsing RFC 4180 CSV content into structured rows.
 */
interface ICsvParser {
    /**
     * Parses a single CSV line into its fields.
     */
    fun parseLine(line: String): List<String>

    /**
     * Lazily parses rows from a [BufferedReader], supporting quoted fields with commas,
     * escaped quotes, and embedded line breaks.
     */
    fun parseRows(reader: BufferedReader): Sequence<List<String>>
}
