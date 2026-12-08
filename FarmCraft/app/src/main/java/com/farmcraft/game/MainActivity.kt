package com.farmcraft.game

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.MotionEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
             View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(FarmView())
    }
}

class FarmView : View(thisContext()) {
    companion object {
        private lateinit var ctx: android.content.Context
        fun thisContext(): android.content.Context = ctx
    }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var seeds = 5
    private var carrots = 0
    private var wood = 0
    private var stones = 0
    private var day = 1
    private val crops = BooleanArray(6)
    private var playerX = 0.5f
    private var playerY = 0.56f
    private var lastAction = "Добро пожаловать на ферму!"

    init { ctx = context }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        c.drawColor(Color.rgb(126, 190, 104))
        p.color = Color.rgb(95, 155, 78)
        c.drawRect(0f, h*0.68f, w, h, p)
        // path
        p.color = Color.rgb(190, 160, 105)
        c.drawRoundRect(w*.35f, h*.12f, w*.65f, h*.9f, 20f, 20f, p)
        // plots
        for (i in 0..5) {
            val x = w*.39f + (i%3)*w*.075f
            val y = h*.30f + (i/3)*h*.19f
            p.color = if (crops[i]) Color.rgb(85, 125, 55) else Color.rgb(115, 78, 48)
            c.drawRoundRect(x, y, x+w*.055f, y+h*.12f, 8f, 8f, p)
            if (crops[i]) {
                p.color = Color.rgb(255, 145, 45)
                c.drawCircle(x+w*.027f, y+h*.065f, h*.022f, p)
                p.color = Color.rgb(40, 115, 45)
                c.drawCircle(x+w*.027f, y+h*.025f, h*.018f, p)
            }
        }
        // player
        p.color = Color.rgb(45, 80, 190)
        c.drawCircle(playerX*w, playerY*h, h*.035f, p)
        p.color = Color.WHITE; p.textSize = h*.035f
        c.drawText("FarmCraft  •  День $day", 24f, h*.08f, p)
        c.drawText("Семена: $seeds   Морковь: $carrots   Дерево: $wood   Камень: $stones", 24f, h*.14f, p)
        c.textSize = h*.027f
        c.drawText(lastAction, 24f, h*.94f, p)
        button(c, w*.78f, h*.22f, w*.96f, h*.34f, "Посадить")
        button(c, w*.78f, h*.39f, w*.96f, h*.51f, "Собрать")
        button(c, w*.78f, h*.56f, w*.96f, h*.68f, "Ресурсы")
        button(c, w*.78f, h*.73f, w*.96f, h*.85f, "След. день")
        p.color = Color.WHITE
        c.drawCircle(w*.12f, h*.76f, h*.09f, p)
        p.color = Color.DKGRAY
        c.drawCircle(w*.12f, h*.76f, h*.035f, p)
    }

    private fun button(c: Canvas, l: Float, t: Float, r: Float, b: Float, label: String) {
        p.color = Color.rgb(75, 105, 65)
        c.drawRoundRect(l,t,r,b,14f,14f,p)
        p.color = Color.WHITE; p.textSize = height*.03f
        c.drawText(label, l+12f, (t+b)/2f+height*.01f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN || e.action == MotionEvent.ACTION_MOVE) {
            val x=e.x/width; val y=e.y/height
            if (x > .77f) {
                when {
                    y in .20f.. .36f -> plant()
                    y in .37f.. .53f -> harvest()
                    y in .54f.. .70f -> gather()
                    y in .71f.. .88f -> { day++; lastAction="Наступил день $day" }
                }
            } else if (x < .25f && y > .6f) {
                playerX = (playerX + .035f).coerceAtMost(.72f)
                lastAction = "Ты прогулялся по ферме."
            } else {
                playerX = x.coerceIn(.25f,.73f); playerY=y.coerceIn(.2f,.85f)
            }
            invalidate()
        }
        return true
    }

    private fun plant() {
        val i=crops.indexOfFirst { !it }
        if (seeds>0 && i>=0) { crops[i]=true; seeds--; lastAction="Посажена морковь!" }
        else lastAction="Нет семян или все грядки заняты."
    }
    private fun harvest() {
        val i=crops.indexOfFirst { it }
        if (i>=0) { crops[i]=false; carrots++; seeds++; lastAction="Урожай собран! +1 морковь" }
        else lastAction="Пока нечего собирать."
    }
    private fun gather() { wood+=1; stones+=1; lastAction="Собраны дерево и камень." }
}
