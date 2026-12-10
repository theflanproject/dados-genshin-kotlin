package com.flandemoras.dadosgenshin

import java.text.Normalizer

internal enum class ProfileColor(val id: Int, val label: String, val argb: Long) {
    IVORY(0, "Marfil", 0xffffeecf),
    GOLD(1, "Dorado", 0xffffd166),
    AQUA(2, "Turquesa", 0xff80f4e0),
    SKY(3, "Celeste", 0xffa0d4ff),
    LILAC(4, "Lila", 0xffdbc2ff),
    PINK(5, "Rosa", 0xffffb9d8);

    companion object {
        fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: IVORY
    }
}

internal class PlayerProfile(rawName: String = "", val color: ProfileColor = ProfileColor.IVORY) {
    val name = cleanNickname(rawName)
    val label get() = name.ifEmpty { "Rival" }

    override fun equals(other: Any?): Boolean =
        other is PlayerProfile && name == other.name && color == other.color

    override fun hashCode(): Int = 31 * name.hashCode() + color.hashCode()
}

internal const val MAX_NICKNAME_BYTES = 192
private val nicknameClusters = Regex("\\X")

internal fun cleanNickname(raw: String): String {
    val filtered = buildString {
        val codePoints = raw.codePoints().iterator()
        while (codePoints.hasNext()) {
            val code = codePoints.nextInt()
            when (Character.getType(code)) {
                Character.SPACE_SEPARATOR.toInt(), Character.LINE_SEPARATOR.toInt(),
                Character.PARAGRAPH_SEPARATOR.toInt() -> append(' ')
                Character.FORMAT.toInt() -> if (code == 0x200c || code == 0x200d) appendCodePoint(code) else Unit
                Character.CONTROL.toInt(), Character.SURROGATE.toInt(), Character.UNASSIGNED.toInt(),
                Character.PRIVATE_USE.toInt() -> Unit
                else -> appendCodePoint(code)
            }
        }
    }
    val normalized = Normalizer.normalize(filtered, Normalizer.Form.NFC).trim()
    var bytes = 0
    val bounded = buildString {
        for (cluster in nicknameClusters.findAll(normalized).take(24)) {
            val size = cluster.value.toByteArray(Charsets.UTF_8).size
            if (bytes + size > MAX_NICKNAME_BYTES) break
            append(cluster.value)
            bytes += size
        }
    }.trimEnd()
    return bounded.takeIf {
        it.codePoints().anyMatch { code ->
            when (Character.getType(code)) {
                Character.FORMAT.toInt(), Character.NON_SPACING_MARK.toInt(),
                Character.ENCLOSING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt(),
                Character.SPACE_SEPARATOR.toInt() -> false
                else -> true
            }
        }
    }.orEmpty()
}
