package com.example.clawdpet

import android.content.Context
import android.graphics.Canvas
import android.view.View

// Окно только со спрайтом: непрозрачное, размером с модель, единственное ловит касания
class SpriteView(ctx: Context, private val pet: PetView) : View(ctx) {
    override fun onDraw(c: Canvas) {
        val ox = (width - pet.spriteW()) / 2f
        val oy = (height - pet.spriteH()) / 2f
        pet.drawSprite(c, ox, oy)
    }
}
