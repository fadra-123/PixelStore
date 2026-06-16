package com.example.pixelstore.data

import android.content.Context
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase

object SeedLoader {

    private const val TAG = "SeedLoader"

    fun loadInto(db: SupportSQLiteDatabase, context: Context, assetName: String = "seed.sql") {
        val raw = try {
            context.assets.open(assetName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.w(TAG, "seed.sql not found in assets: ${e.message}")
            return
        }

        val cleaned = stripCommentsAndPragmas(raw)
        val statements = splitStatements(cleaned)

        for (stmt in statements) {
            val normalized = stmt
                .replace("`", "")
                .replace("\\'", "''")
                .trim()

            if (normalized.isEmpty()) continue

            val upper = normalized.uppercase()
            if (!upper.startsWith("INSERT INTO GAMES")) {
                // ignore CREATE TABLE / SET / LOCK / etc.
                continue
            }

            try {
                db.execSQL(normalized)
            } catch (e: Exception) {
                Log.w(TAG, "Skipping malformed insert: ${e.message} :: ${normalized.take(80)}")
            }
        }
    }

    private fun stripCommentsAndPragmas(sql: String): String {
        // remove /* ... */ block comments
        val noBlock = Regex("/\\*[\\s\\S]*?\\*/").replace(sql, "")
        val sb = StringBuilder()
        for (line in noBlock.lineSequence()) {
            val trimmed = line.trimStart()
            if (trimmed.startsWith("--") || trimmed.startsWith("#")) continue
            val upper = trimmed.uppercase()
            if (
                upper.startsWith("SET ") ||
                upper.startsWith("START TRANSACTION") ||
                upper.startsWith("COMMIT") ||
                upper.startsWith("LOCK TABLES") ||
                upper.startsWith("UNLOCK TABLES") ||
                upper.startsWith("USE ") ||
                upper.startsWith("CREATE DATABASE") ||
                upper.startsWith("DROP TABLE") ||
                upper.startsWith("CREATE TABLE") ||
                upper.startsWith("ALTER TABLE")
            ) continue
            sb.append(line).append('\n')
        }
        return sb.toString()
    }

    /**
     * Split SQL by ';' but respect single-quoted strings (with '' as escape).
     */
    private fun splitStatements(sql: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inString = false
        var i = 0
        while (i < sql.length) {
            val c = sql[i]
            when {
                c == '\'' -> {
                    if (inString && i + 1 < sql.length && sql[i + 1] == '\'') {
                        // escaped quote
                        current.append("''")
                        i += 2
                        continue
                    }
                    inString = !inString
                    current.append(c)
                }
                c == ';' && !inString -> {
                    val s = current.toString().trim()
                    if (s.isNotEmpty()) result.add(s)
                    current.setLength(0)
                }
                else -> current.append(c)
            }
            i++
        }
        val tail = current.toString().trim()
        if (tail.isNotEmpty()) result.add(tail)
        return result
    }
}
