package com.flandemoras.dadosgenshin

import java.io.DataInput
import java.io.DataOutput
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException

internal data class RivalCounts(val bag: Int, val reserve: Int) {
    init {
        require(bag >= 0 && reserve >= 0 && bag.toLong() + reserve <= Int.MAX_VALUE)
    }
}

internal fun Board.rivalCounts(): RivalCounts {
    val reserve = dice.count { it.zone == Zone.KEEP }
    return RivalCounts(dice.size - reserve, reserve)
}

internal data class RivalSnapshot(val counts: RivalCounts, val profile: PlayerProfile = PlayerProfile())

// The RFCOMM service selects the version before either side writes a frame.
internal enum class RivalProtocol(private val version: Int) {
    LEGACY(1),
    PROFILE(2);

    fun write(output: DataOutput, snapshot: RivalSnapshot) {
        output.writeByte(version)
        output.writeInt(snapshot.counts.bag)
        output.writeInt(snapshot.counts.reserve)
        if (this == PROFILE) {
            val name = snapshot.profile.name.toByteArray(Charsets.UTF_8)
            output.writeByte(snapshot.profile.color.id)
            output.writeByte(name.size)
            output.write(name)
        }
    }

    fun read(input: DataInput): RivalSnapshot {
        if (input.readUnsignedByte() != version) throw IOException("Versión de protocolo desconocida")
        val bag = input.readInt()
        val reserve = input.readInt()
        val counts = try {
            RivalCounts(bag, reserve)
        } catch (error: IllegalArgumentException) {
            throw IOException("Conteo de dados inválido", error)
        }
        if (this == LEGACY) return RivalSnapshot(counts)

        val color = ProfileColor.fromId(input.readUnsignedByte())
        val size = input.readUnsignedByte()
        if (size > MAX_NICKNAME_BYTES) throw IOException("Apodo demasiado largo")
        val bytes = ByteArray(size).also { input.readFully(it) }
        val name = try {
            Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
        } catch (error: CharacterCodingException) {
            throw IOException("Apodo inválido", error)
        }
        return RivalSnapshot(counts, PlayerProfile(name, color))
    }
}
