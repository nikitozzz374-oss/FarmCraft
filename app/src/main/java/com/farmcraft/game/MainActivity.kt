package com.farmcraft.game

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.MotionEvent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or
             View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
             View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(FarmView(this))
    }
}

class FarmView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val prefs = context.getSharedPreferences("farm_save", 0)

    private var seeds = 5
    private var carrots = 0
    private var wood = 0
    private var stones = 0
    private var day = 1
    private var axes = 0
    private var pickaxes = 0
    private var craftMode = false

    private val crops = BooleanArray(6)
    private var playerX = 0.5f
    private var playerY = 0.56f
    private var lastAction = "Добро пожаловать на ферму!"
    private var dialogue = ""

    private val npcNames = arrayOf("Борис", "Марья", "Анна", "Виктор", "Лиза")
    private val npcLines = arrayOf(
        "Привет! На ферме всегда найдётся работа.",
        "Заглядывай в деревню, у меня есть семена.",
        "Какая прекрасная погода для урожая!",
        "Для инструментов загляни в мастерскую.",
        "Я присматриваю за садом. Удачного дня!"
    )
    private val npcPositions = arrayOf(
        0.14f to 0.42f, 0.25f to 0.65f, 0.69f to 0.42f,
        0.14f to 0.80f, 0.69f to 0.76f
    )
    private val npcSprites = arrayOf(
        "npc_farmer.png", "npc_elder.png", "npc_woman.png",
        "npc_shopkeeper.png", "npc_gardener.png"
    )
    private val npcBitmaps = arrayOfNulls<Bitmap>(npcSprites.size)

    init {
        seeds = prefs.getInt("seeds", 5)
        carrots = prefs.getInt("carrots", 0)
        wood = prefs.getInt("wood", 0)
        stones = prefs.getInt("stones", 0)
        day = prefs.getInt("day", 1)
        axes = prefs.getInt("axes", 0)
        pickaxes = prefs.getInt("pickaxes", 0)
        val saved = prefs.getString("crops", "000000") ?: "000000"
        for (i in crops.indices) crops[i] = saved.getOrNull(i) == '1'

        for (i in npcSprites.indices) {
            try {
                context.assets.open(npcSprites[i]).use { stream ->
                    npcBitmaps[i] = BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                npcBitmaps[i] = null
            }
        }
    }

    private fun save() {
        prefs.edit()
            .putInt("seeds", seeds).putInt("carrots", carrots)
            .putInt("wood", wood).putInt("stones", stones)
            .putInt("day", day).putInt("axes", axes)
            .putInt("pickaxes", pickaxes)
            .putString("crops", crops.joinToString("") { if (it) "1" else "0" })
            .apply()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        c.drawColor(Color.rgb(126, 190, 104))

        p.color = Color.rgb(95, 155, 78)
        c.drawRect(0f, h*.68f, w, h, p)
        p.color = Color.rgb(190, 160, 105)
        c.drawRoundRect(w*.35f, h*.12f, w*.65f, h*.9f, 20f, 20f, p)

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

        // Жители деревни — вырезанные спрайты из присланного набора.
        for (i in npcPositions.indices) {
            val (nx, ny) = npcPositions[i]
            val bitmap = npcBitmaps[i]
            if (bitmap != null) {
                val spriteH = h * .135f
                val spriteW = spriteH * bitmap.width / bitmap.height.toFloat()
                val dst = RectF(nx*w-spriteW/2f, ny*h-spriteH, nx*w+spriteW/2f, ny*h)
                c.drawBitmap(bitmap, null, dst, spritePaint)
            } else {
                p.color = Color.rgb(135, 75, 45)
                c.drawCircle(nx*w, ny*h-h*.05f, h*.025f, p)
                p.color = Color.rgb(45, 80, 190)
                c.drawRect(nx*w-h*.018f, ny*h-h*.025f, nx*w+h*.018f, ny*h, p)
            }
        }

        p.color = Color.rgb(45, 80, 190)
        c.drawCircle(playerX*w, playerY*h, h*.025f, p)

        p.color = Color.WHITE
        p.textSize = h*.032f
        c.drawText("FarmCraft  •  День $day", 24f, h*.07f, p)
        p.textSize = h*.023f
        c.drawText("Семена: $seeds   Морковь: $carrots", 24f, h*.13f, p)
        c.drawText("Дерево: $wood   Камень: $stones", 24f, h*.18f, p)
        c.drawText("Топоры: $axes   Кирки: $pickaxes", 24f, h*.23f, p)

        button(c, w*.78f, h*.20f, w*.97f, h*.32f, "Посадить")
        button(c, w*.78f, h*.35f, w*.97f, h*.47f, "Собрать")
        button(c, w*.78f, h*.50f, w*.97f, h*.62f, "Ресурсы")
        button(c, w*.78f, h*.65f, w*.97f, h*.77f, "Крафт")
        button(c, w*.78f, h*.80f, w*.97f, h*.92f, "След. день")

        if (craftMode) {
            p.color = Color.rgb(55, 75, 48)
            c.drawRoundRect(w*.20f, h*.30f, w*.73f, h*.72f, 20f, 20f, p)
            p.color = Color.WHITE
            p.textSize = h*.035f
            c.drawText("МАСТЕРСКАЯ", w*.34f, h*.36f, p)
            button(c, w*.27f, h*.40f, w*.66f, h*.51f, "Топор: 3 дерева, 2 камня")
            button(c, w*.27f, h*.55f, w*.66f, h*.66f, "Кирка: 2 дерева, 3 камня")
        }

        if (dialogue.isNotEmpty()) {
            p.color = Color.rgb(42, 48, 39)
            c.drawRoundRect(w*.04f, h*.84f, w*.75f, h*.94f, 14f, 14f, p)
            p.color = Color.WHITE
            p.textSize = h*.022f
            c.drawText(dialogue, w*.06f, h*.90f, p)
        }
        p.color = Color.WHITE
        p.textSize = h*.020f
        c.drawText(lastAction, 24f, h*.975f, p)
    }

    private fun button(c: Canvas, l: Float, t: Float, r: Float, b: Float, label: String) {
        p.color = Color.rgb(75, 105, 65)
        c.drawRoundRect(l, t, r, b, 12f, 12f, p)
        p.color = Color.WHITE
        p.textSize = height*.023f
        c.drawText(label, l+8f, (t+b)/2f+height*.008f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action != MotionEvent.ACTION_DOWN) return true
        val x = e.x / width
        val y = e.y / height

        for (i in npcPositions.indices) {
            val (nx, ny) = npcPositions[i]
            if (kotlin.math.abs(x-nx) < .065f && y > ny-.15f && y < ny+.025f) {
                dialogue = "${npcNames[i]}: ${npcLines[i]}"
                lastAction = "Ты поговорил с жителем деревни."
                invalidate()
                return true
            }
        }
        if (dialogue.isNotEmpty()) dialogue = ""

        if (craftMode && x in .20f.. .73f) {
            when {
                y in .40f.. .51f -> craftAxe()
                y in .55f.. .66f -> craftPickaxe()
                else -> craftMode = false
            }
        } else if (x > .77f) {
            when {
                y in .20f.. .32f -> plant()
                y in .35f.. .47f -> harvest()
                y in .50f.. .62f -> gather()
                y in .65f.. .77f -> craftMode = !craftMode
                y in .80f.. .93f -> { day++; lastAction = "Наступил день $day" }
            }
        } else {
            playerX = x.coerceIn(.25f, .73f)
            playerY = y.coerceIn(.2f, .85f)
            lastAction = "Ты прогулялся по ферме."
        }
        save()
        invalidate()
        return true
    }

    private fun plant() {
        val i = crops.indexOfFirst { !it }
        if (seeds > 0 && i >= 0) {
            crops[i] = true; seeds--; lastAction = "Морковь посажена!"
        } else lastAction = "Нет семян или грядки заняты."
    }

    private fun harvest() {
        val i = crops.indexOfFirst { it }
        if (i >= 0) {
            crops[i] = false; carrots++; seeds++
            lastAction = "Урожай собран! +1 морковь"
        } else lastAction = "Пока нечего собирать."
    }

    private fun gather() {
        val gainedWood = if (axes > 0) 2 else 1
        val gainedStone = if (pickaxes > 0) 2 else 1
        wood += gainedWood; stones += gainedStone
        lastAction = "Добыто: дерево +$gainedWood, камень +$gainedStone"
    }

    private fun craftAxe() {
        if (wood >= 3 && stones >= 2) {
            wood -= 3; stones -= 2; axes++
            lastAction = "Создан топор!"; craftMode = false
        } else lastAction = "Нужно 3 дерева и 2 камня."
    }

    private fun craftPickaxe() {
        if (wood >= 2 && stones >= 3) {
            wood -= 2; stones -= 3; pickaxes++
            lastAction = "Создана кирка!"; craftMode = false
        } else lastAction = "Нужно 2 дерева и 3 камня."
    }
}
