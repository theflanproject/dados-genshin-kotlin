package com.flandemoras.dadosgenshin

import kotlin.random.Random

enum class Face(val label: String) {
    ANEMO("Anemo"), CRYO("Cryo"), DENDRO("Dendro"), ELECTRO("Electro"),
    GEO("Geo"), HYDRO("Hydro"), PYRO("Pyro"), OMNI("Omni");

    fun next(): Face = entries[(ordinal + 1) % entries.size]
}

enum class Zone(val label: String) { ROLL("Bolsa"), KEEP("Reserva") }

data class Die(
    val id: Int,
    val face: Face = Face.OMNI,
    val zone: Zone = Zone.ROLL,
    val angle: Int
)

data class Board(val dice: List<Die> = emptyList(), val nextId: Int = 0) {
    fun add(random: Random = Random.Default) = copy(
        dice = dice + Die(id = nextId, angle = random.nextInt(-20, 21)),
        nextId = nextId + 1
    )

    fun remove(held: Boolean): Board {
        if (held) return copy(dice = emptyList())
        val lastActive = dice.indexOfLast { it.zone == Zone.ROLL }
        if (lastActive < 0) return this
        return copy(dice = dice.filterIndexed { index, _ -> index != lastActive })
    }

    fun roll(random: Random = Random.Default) = copy(dice = dice.map { die ->
        if (die.zone == Zone.KEEP) die
        else die.copy(face = Face.entries.random(random), angle = random.nextInt(-30, 31))
    })

    fun tap(id: Int) = copy(dice = dice.map { if (it.id == id) it.copy(face = it.face.next()) else it })

    fun moveAll(from: Zone): Board {
        val (moving, existing) = dice.partition { it.zone == from }
        if (moving.isEmpty()) return this
        val destination = if (from == Zone.ROLL) Zone.KEEP else Zone.ROLL
        return copy(dice = existing + moving.map { it.copy(zone = destination) })
    }

    fun drop(id: Int, zone: Zone?) = copy(dice = dice.mapNotNull {
        when {
            it.id != id -> it
            zone == null -> null
            else -> it.copy(zone = zone)
        }
    })
}

data class Food(val id: Int, val name: String)

fun drawFoods(foods: List<Food>, random: Random = Random.Default): List<Food> =
    foods.distinctBy(Food::id).shuffled(random).take(3)
