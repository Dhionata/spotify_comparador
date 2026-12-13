package spotify.csv

import java.io.BufferedReader

/**
 * Fast, single-pass RFC 4180 compliant CSV parser.
 * Handles UTF-8 BOM, quoted fields, embedded commas, escaped quotes (""), and multiline quoted fields.
 */
class Rfc4180CsvParser(
    private val delimiter: Char = ','
) : ICsvParser {

    override fun parseLine(line: String): List<String> {
        val cleaned = line.removePrefix(UTF8_BOM)
        val fields = ArrayList<String>(16)
        val current = StringBuilder(64)
        var inQuotes = false
        var i = 0
        val len = cleaned.length

        while (i < len) {
            val ch = cleaned[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < len && cleaned[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    current.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    delimiter -> {
                        fields.add(current.toString())
                        current.setLength(0)
                    }
                    else -> current.append(ch)
                }
            }
            i++
        }
        fields.add(current.toString())
        return fields
    }

    override fun parseRows(reader: BufferedReader): Sequence<List<String>> = sequence {
        val fields = ArrayList<String>(16)
        val current = StringBuilder(64)
        var inQuotes = false
        var isFirstChar = true

        while (true) {
            val rawLine = reader.readLine() ?: break
            val line = if (isFirstChar) {
                isFirstChar = false
                rawLine.removePrefix(UTF8_BOM)
            } else {
                rawLine
            }

            if (!inQuotes && line.isEmpty()) {
                continue
            }

            if (inQuotes) {
                current.append('\n')
            }

            var i = 0
            val len = line.length
            while (i < len) {
                val ch = line[i]
                if (inQuotes) {
                    if (ch == '"') {
                        if (i + 1 < len && line[i + 1] == '"') {
                            current.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        current.append(ch)
                    }
                } else {
                    when (ch) {
                        '"' -> inQuotes = true
                        delimiter -> {
                            fields.add(current.toString())
                            current.setLength(0)
                        }
                        else -> current.append(ch)
                    }
                }
                i++
            }

            if (!inQuotes) {
                fields.add(current.toString())
                yield(ArrayList(fields))
                fields.clear()
                current.setLength(0)
            }
        }

        if (fields.isNotEmpty() || current.isNotEmpty()) {
            fields.add(current.toString())
            yield(ArrayList(fields))
        }
    }

    companion object {
        private const val UTF8_BOM = "\uFEFF"
    }
}
