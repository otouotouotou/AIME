package com.shunti.japaneseime

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View

/**
 * キーボードの上の ⚙ から開くメニュー (キーボードの場所に出す)。
 * フローティング・テーマ・辞書に登録・アプリの設定・キーボードの切替・閉じる のタイルだけ。
 * (クリップボード履歴はフォークで削除。空いた下半分はタイルを縦に伸ばして詰める)
 * 描画も当たり判定も自前。
 */
@SuppressLint("ViewConstructor")
class MenuView(context: Context, private val host: Host, private val haptic: () -> Unit) : View(context) {

    interface Host {
        val floating: Boolean
        val themeLabel: String
        fun toggleFloating()
        val canSplit: Boolean        // 左右に分けられる広さの画面か
        val split: Boolean
        fun toggleSplit()
        fun cycleTheme()
        fun openApp(section: String?)
        fun showImePicker()
        fun closeMenu()
    }

    var theme: Map<String, Int> = emptyMap()
        set(v) { field = v; invalidate() }
    var totalH = 0f

    private val dp = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = JpFont.get(context) }
    private var hits: List<Pair<RectF, () -> Unit>> = emptyList()
    private var pressed: RectF? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), totalH.toInt())
    }

    override fun onDraw(canvas: Canvas) {
        paint.color = theme.getValue("panelBg")
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        val out = ArrayList<Pair<RectF, () -> Unit>>()
        val tiles = listOf(
            Triple("フローティング", host.floating) { host.toggleFloating() },
            Triple("テーマ: ${host.themeLabel}", false) { host.cycleTheme() },
            Triple("辞書に登録", false) { host.openApp("dict") },
            Triple("アプリの設定", false) { host.openApp(null) },
            Triple("キーボード切替", false) { host.showImePicker() },
            Triple("閉じる", false) { host.closeMenu() },
        ) + (if (host.canSplit) listOf(Triple("左右に分ける", host.split) { host.toggleSplit() }) else emptyList())
        val cols = 3   // フォークは 3 列 (本家 1.4.2 は 4〜5 列)
        val rows = (tiles.size + cols - 1) / cols
        val tw = (width - 8 * dp) / cols
        // 下半分が空かないよう、タイルを縦に伸ばして全体を埋める (最低でも元の 46dp)
        val th = maxOf(46 * dp, (height - 12 * dp) / rows)
        for ((i, t) in tiles.withIndex()) {
            val l = 4 * dp + (i % cols) * tw
            val top = 6 * dp + (i / cols) * th
            val r = RectF(l + 3 * dp, top + 3 * dp, l + tw - 3 * dp, top + th - 3 * dp)
            paint.color = theme.getValue(if (r == pressed) "funcBg" else if (t.second) "accentSoft" else "specialBg")
            canvas.drawRoundRect(r, 8 * dp, 8 * dp, paint)
            label(canvas, t.first, r, 13f, if (t.second) "accentStrong" else "textPrimary")
            out.add(r to t.third)
        }
        hits = out
    }

    private fun label(canvas: Canvas, s: String, r: RectF, sp: Float, color: String) {
        text.textSize = sp * dp
        text.color = theme.getValue(color)
        text.textAlign = Paint.Align.CENTER
        // ボタンの字は、入り切るまで小さくする (それでも入らなければ … で切る)
        while (text.measureText(s) > r.width() - 8 * dp && text.textSize > 9 * dp) text.textSize -= dp
        val t = TextUtils.ellipsize(s, text, r.width() - 8 * dp, TextUtils.TruncateAt.END).toString()
        canvas.drawText(t, r.centerX(), r.centerY() - (text.descent() + text.ascent()) / 2, text)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressed = hits.firstOrNull { it.first.contains(e.x, e.y) }?.first
                if (pressed != null) haptic()
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                val hit = hits.firstOrNull { it.first.contains(e.x, e.y) }
                if (hit != null && hit.first == pressed) hit.second()
                pressed = null
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> {
                pressed = null
                invalidate()
            }
        }
        return true
    }

    /** メニューを開き直したとき (履歴が無くなったので、今は何もしない) */
    fun reset() {}
}
