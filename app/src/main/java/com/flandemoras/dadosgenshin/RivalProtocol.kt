package com.flandemoras.dadosgenshin

import java.io.DataInput
import java.io.DataOutput
import java.io.IOException

internal data class RivalCounts(val bag: Int, val reserve: Int) {
    init {
        require(bag >= 0 && reserve >= 0 && bag.toLong() + reserve <= Int.MAX_VALUE)
    }
}

internal fun Board.rivalCounts(): RivalCounts {
    val reserve = dice.count { it.zone == Zone.KEEP }
    return RivalCounts(dice.size - reserve, reserve)
}

// A frame is exactly nine bytes: one protocol version and two big-endian signed integers.
internal object RivalProtocol {
    private const val VERSION = 1

    fun write(output: DataOutput, counts: RivalCounts) {
        output.writeByte(VERSION)
        output.writeInt(counts.bag)
        output.writeInt(counts.reserve)
    }

    fun read(input: DataInput): RivalCounts {
        if (input.readUnsignedByte() != VERSION) throw IOException("Versión de protocolo desconocida")
        val bag = input.readInt()
        val reserve = input.readInt()
        return try {
            RivalCounts(bag, reserve)
        } catch (error: IllegalArgumentException) {
            throw IOException("Conteo de dados inválido", error)
        }
    }
}
