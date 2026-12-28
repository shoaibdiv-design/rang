package com.shobi.fieldtracker

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor

/**
 * Home > My sales for order bookers: this month and last month from Odoo
 * (posted invoices only, incl. tax, returns deducted). Figures change ONLY when the
 * booker taps Sync; the last synced copy is kept on the phone and shown offline.
 * Developed by Shobi.
 */
class SalesUi(
    private val act: MainActivity,
    private val prefs: Prefs,
    private val box: LinearLayout,
    private val worker: Executor,
    private val post: (Runnable) -> Unit,
) {
    private var syncing = false
    private var history = false          // false = tiles, true = month history
    private var month = 0                // 0 = this month, 1 = last month (history view)
    private var error = ""
    private var shownKey = ""

    private val money: NumberFormat = NumberFormat.getIntegerInstance(Locale.US)
    private fun num(v: Double) = money.format(Math.round(v))
    private fun qty(v: Double) = if (v == Math.floor(v)) v.toLong().toString() else String.format(Locale.US, "%.1f", v)
    private fun dp(v: Int) = (v * act.resources.displayMetrics.density).toInt()
    private fun color(id: Int) = ContextCompat.getColor(act, id)

    private fun text(v: CharSequence, sp: Float = 14f, bold: Boolean = false, colorRes: Int? = null): TextView {
        val tv = TextView(act)
        tv.text = v
        tv.textSize = sp
        if (bold) tv.setTypeface(tv.typeface, Typeface.BOLD)
        if (colorRes != null) tv.setTextColor(color(colorRes))
        return tv
    }

    private fun rounded(bg: Int, radius: Int = 12, stroke: Int? = null): GradientDrawable {
        val d = GradientDrawable()
        d.cornerRadius = dp(radius).toFloat()
        d.setColor(bg)
        if (stroke != null) d.setStroke(dp(1), stroke)
        return d
    }

    private fun lp(top: Int = 0): LinearLayout.LayoutParams {
        val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p.topMargin = dp(top)
        return p
    }

    private fun card(): LinearLayout {
        val c = LinearLayout(act)
        c.orientation = LinearLayout.VERTICAL
        c.background = rounded(0xFFFFFFFF.toInt(), 10, 0xFFD3D1C7.toInt())
        c.setPadding(dp(12), dp(9), dp(12), dp(9))
        return c
    }

    private fun summary(): JSONObject? = try {
        if (prefs.salesSummary.isEmpty()) null else JSONObject(prefs.salesSummary)
    } catch (e: Exception) { null }

    /** Called by the Home screen on every refresh; rebuilds only when something changed. */
    fun render(isBooker: Boolean) {
        val key = "$isBooker|${prefs.salesSyncedAt}|$syncing|$history|$month|$error"
        if (key == shownKey) return
        shownKey = key
        box.removeAllViews()
        box.visibility = if (isBooker) View.VISIBLE else View.GONE
        if (!isBooker) return
        if (history) renderHistory() else renderTiles()
    }

    private fun redraw() { shownKey = ""; render(prefs.isBooker) }

    // ------------------------------------------------------------------ header with Sync
    private fun header(title: String) {
        val row = LinearLayout(act)
        row.gravity = Gravity.CENTER_VERTICAL
        row.addView(text(title, 16f, bold = true), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val b = text(if (syncing) "Syncing…" else "⟳ Sync", 13f, bold = true)
        b.setTextColor(0xFFFFFFFF.toInt())
        b.background = rounded(color(R.color.brand), 16)
        b.setPadding(dp(14), dp(6), dp(14), dp(6))
        b.setOnClickListener { if (!syncing) sync() }
        row.addView(b)
        box.addView(row, lp(8))
        val at = prefs.salesSyncedAt
        box.addView(text(if (at > 0) "Last synced: " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date(at))
                         else "Not synced yet – tap ⟳ Sync to load your sales.", 11f, colorRes = R.color.off_text), lp(2))
        if (error.isNotEmpty()) {
            val e = text(error, 12f, colorRes = R.color.warn_text)
            e.background = rounded(color(R.color.warn_bg), 8)
            e.setPadding(dp(10), dp(6), dp(10), dp(6))
            box.addView(e, lp(6))
        }
    }

    private fun sync() {
        syncing = true
        error = ""
        redraw()
        worker.execute {
            var err: String? = null
            var data: JSONObject? = null
            try {
                data = Api.post(prefs, Api.BOOKER_SALES, JSONObject()).optJSONObject("data")
            } catch (e: ApiException) {
                err = if (e.httpCode == 404) "My sales is not set up in Odoo yet. Ask the office to install the sales dashboard."
                      else e.message
            } catch (e: Exception) {
                err = "No connection. Showing the last synced figures."
            }
            post(Runnable {
                syncing = false
                if (data != null) {
                    prefs.salesSummary = data.toString()
                    prefs.salesSyncedAt = System.currentTimeMillis()
                    Toast.makeText(act, "My sales synced.", Toast.LENGTH_SHORT).show()
                } else {
                    error = err ?: "Something went wrong."
                }
                redraw()
            })
        }
    }

    // ------------------------------------------------------------------ tiles
    private fun tile(label: String, value: String, sub: String, onClick: (() -> Unit)? = null): LinearLayout {
        val t = card()
        t.addView(text(label, 11f, colorRes = R.color.off_text))
        t.addView(text(value, 19f, bold = true, colorRes = R.color.brand))
        if (sub.isNotEmpty()) t.addView(text(sub, 10.5f, colorRes = R.color.off_text))
        if (onClick != null) t.setOnClickListener { onClick() }
        return t
    }

    private fun pair(a: View, b: View) {
        val row = LinearLayout(act)
        val pa = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        pa.rightMargin = dp(4)
        val pb = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        pb.leftMargin = dp(4)
        row.addView(a, pa)
        row.addView(b, pb)
        box.addView(row, lp(8))
    }

    private fun renderTiles() {
        val d = summary()
        val months = d?.optJSONArray("months")
        val m = months?.optJSONObject(0)
        header("My sales" + (m?.let { " – " + it.optString("label") } ?: ""))
        if (d == null || m == null) return
        val cur = d.optString("currency", "Rs")
        val change = if (d.isNull("change_pct")) "" else {
            val c = d.optDouble("change_pct")
            " · " + (if (c >= 0) "▲ " else "▼ ") + qty(Math.abs(c)) + "%"
        }
        val main = tile("Invoiced sales this month (incl. tax)", "$cur ${num(m.optDouble("amount"))}",
            "Last month same day: $cur ${num(d.optDouble("last_month_same_day"))}$change  ›") { history = true; month = 0; redraw() }
        box.addView(main, lp(8))
        val today = d.optJSONObject("today") ?: JSONObject()
        pair(tile("Boxes", qty(m.optDouble("boxes")), "this month"),
             tile("Invoices", m.optInt("invoices").toString(),
                  "Customers ${m.optInt("customers")}" + (if (m.optInt("returns") > 0) " · returns ${m.optInt("returns")}" else "")))
        pair(tile("Today (posted)", "$cur ${num(today.optDouble("amount"))}",
                  "${qty(today.optDouble("boxes"))} boxes · ${today.optInt("invoices")} invoices"),
             tile("Wholesale invoices", m.optInt("wholesale").toString(), "5+ boxes"))
        val top = m.optJSONArray("top_products") ?: JSONArray()
        if (top.length() > 0) {
            val c = card()
            c.addView(text("Top products this month", 12f, bold = true))
            for (i in 0 until top.length()) {
                val p = top.getJSONObject(i)
                c.addView(line(p.optString("name"), qty(p.optDouble("boxes")) + " box"))
            }
            box.addView(c, lp(8))
        }
        box.addView(text("Posted invoices only, incl. tax; returns deducted. Changes only when you tap ⟳ Sync.",
            10.5f, colorRes = R.color.off_text), lp(4))
    }

    private fun line(left: String, right: String, bold: Boolean = false): LinearLayout {
        val r = LinearLayout(act)
        r.setPadding(0, dp(3), 0, dp(3))
        r.addView(text(left, 12f, bold = bold), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        r.addView(text(right, 12f, bold = bold))
        return r
    }

    // ------------------------------------------------------------------ history (2 months)
    private fun renderHistory() {
        val back = text("‹ My sales", 15f, bold = true, colorRes = R.color.brand)
        back.setPadding(0, dp(8), 0, dp(2))
        back.setOnClickListener { history = false; redraw() }
        box.addView(back, lp(2))
        header("This month and last month")
        val d = summary() ?: return
        val cur = d.optString("currency", "Rs")
        val months = d.optJSONArray("months") ?: JSONArray()
        val c = card()
        c.addView(line("Month", "Boxes · Incl. tax", bold = true))
        for (i in 0 until months.length()) {
            val m = months.getJSONObject(i)
            val r = line((if (i == 0) m.optString("label") + " (so far)" else m.optString("label")) + if (i == month) "  ●" else "",
                qty(m.optDouble("boxes")) + " · $cur " + num(m.optDouble("amount")), bold = i == month)
            r.setOnClickListener { month = i; redraw() }
            c.addView(r)
        }
        box.addView(c, lp(8))
        val m = months.optJSONObject(month) ?: return
        val list = m.optJSONArray("by_customer") ?: JSONArray()
        val cc = card()
        cc.addView(text(m.optString("label") + " by customer", 12f, bold = true))
        if (list.length() == 0) cc.addView(text("No posted invoices.", 12f, colorRes = R.color.off_text))
        for (i in 0 until list.length()) {
            val r = list.getJSONObject(i)
            cc.addView(line(r.optString("name"), qty(r.optDouble("boxes")) + " box · $cur " + num(r.optDouble("amount"))))
        }
        box.addView(cc, lp(8))
        box.addView(text("Tap a month to see its customers. Figures from the last ⟳ Sync.", 10.5f, colorRes = R.color.off_text), lp(4))
    }
}
