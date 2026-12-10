package com.flandemoras.dadosgenshin

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper

enum class DiceSound(val resource: Int) {
    BUTTON(R.raw.button_click), FACE(R.raw.dice_click), ROLL(R.raw.dice_roll), REMOVE(R.raw.removed)
}

class DiceAudio(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(5).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val handler = Handler(Looper.getMainLooper())
    private val samples = DiceSound.entries.associateWith { pool.load(context, it.resource, 1) }

    fun play(sound: DiceSound) {
        val stream = pool.play(samples.getValue(sound), 1f, 1f, 1, 0, 1f)
        if (sound == DiceSound.ROLL && stream != 0) {
            handler.postDelayed({ pool.stop(stream) }, 1000)
        }
    }

    fun close() {
        handler.removeCallbacksAndMessages(null)
        pool.release()
    }
}
