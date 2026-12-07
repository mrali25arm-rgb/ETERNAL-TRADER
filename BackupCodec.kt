package com.eternaltrader.app.data

import org.json.JSONArray
import org.json.JSONObject

object BackupCodec {
    fun encode(trades: List<Trade>): ByteArray {
        val root = JSONObject()
        root.put("app", "ETERNAL_TRADER")
        root.put("backupVersion", 1)
        val items = JSONArray()
        trades.forEach { t ->
            items.put(JSONObject().apply {
                put("date", t.date)
                put("time", t.time)
                put("direction", t.direction)
                put("entry1", t.entry1 ?: JSONObject.NULL)
                put("entry2", t.entry2 ?: JSONObject.NULL)
                put("stopLoss", t.stopLoss ?: JSONObject.NULL)
                put("takeProfit", t.takeProfit ?: JSONObject.NULL)
                put("outcome", t.outcome)
                put("pipResult", t.pipResult ?: JSONObject.NULL)
                put("confirmations", t.confirmations)
                put("notes", t.notes)
            })
        }
        root.put("trades", items)
        return root.toString(2).toByteArray(Charsets.UTF_8)
    }

    fun decode(bytes: ByteArray): List<Trade> {
        val root = JSONObject(bytes.toString(Charsets.UTF_8))
        require(root.optString("app") == "ETERNAL_TRADER") { "این فایل پشتیبان ETERNAL TRADER نیست." }
        require(root.optInt("backupVersion") == 1) { "نسخه فایل پشتیبان پشتیبانی نمی‌شود." }
        val items = root.getJSONArray("trades")
        return buildList {
            for (i in 0 until items.length()) {
                val o = items.getJSONObject(i)
                fun number(key: String): Double? =
                    if (o.isNull(key)) null else o.optDouble(key)
                add(Trade(
                    date = o.optString("date"),
                    time = o.optString("time"),
                    direction = o.optString("direction"),
                    entry1 = number("entry1"),
                    entry2 = number("entry2"),
                    stopLoss = number("stopLoss"),
                    takeProfit = number("takeProfit"),
                    outcome = o.optString("outcome"),
                    pipResult = number("pipResult"),
                    confirmations = o.optInt("confirmations"),
                    notes = o.optString("notes")
                ))
            }
        }
    }
}
