package com.flandemoras.dadosgenshin

import android.content.Context

fun loadFoods(context: Context): List<Food> =
    context.assets.open("foods.tsv").bufferedReader().useLines { lines ->
        lines.map { line ->
            val (id, name) = line.split('\t', limit = 2)
            Food(id.toInt(), name)
        }.toList()
    }

data class Reaction(
    val name: String,
    val elements: List<Face>,
    val bonus: Int,
    val effect: String,
    val appliedTo: List<Face> = emptyList()
)

private val dispersibleElements = listOf(Face.PYRO, Face.HYDRO, Face.ELECTRO, Face.CRYO)
private const val PENETRATING_DAMAGE =
    "+1 al golpe y 1 de Daño Penetrante a los demás personajes de ese equipo."

val basicReactions = listOf(
    Reaction("Derretido", listOf(Face.PYRO, Face.CRYO), 2, "+2 al golpe."),
    Reaction("Vaporización", listOf(Face.PYRO, Face.HYDRO), 2, "+2 al golpe."),
    Reaction("Sobrecarga", listOf(Face.PYRO, Face.ELECTRO), 2,
        "+2 al golpe. Si el rival golpeado está en combate, cámbialo al siguiente."),
    Reaction("Congelación", listOf(Face.CRYO, Face.HYDRO), 1,
        "+1 al golpe. El objetivo no puede usar habilidades hasta el fin de ronda. Si antes recibe daño Físico o Pyro, ese golpe gana +2 y descongela."),
    Reaction("Torbellino", listOf(Face.ANEMO), 0,
        "1 de daño del elemento dispersado a los demás personajes de ese equipo. El golpe inicial conserva su daño base.",
        dispersibleElements),
    Reaction("Cristalización", listOf(Face.GEO), 1,
        "+1 al golpe. Da 1 de escudo a tu equipo para tu personaje en combate (máx. 2).", dispersibleElements),
    Reaction("Superconductor", listOf(Face.ELECTRO, Face.CRYO), 1, PENETRATING_DAMAGE),
    Reaction("Electrocargado", listOf(Face.ELECTRO, Face.HYDRO), 1, PENETRATING_DAMAGE),
    Reaction("Quemadura", listOf(Face.DENDRO, Face.PYRO), 1,
        "+1 al golpe. Invoca Llama ardiente. En la fase final inflige 1 Pyro. Empieza con 1 uso (máx. 2 acumulados)."),
    Reaction("Florecimiento", listOf(Face.DENDRO, Face.HYDRO), 1,
        "+1 al golpe. Núcleo Dendro. Tu próximo golpe Pyro o Electro al rival en combate inflige +2. Un uso."),
    Reaction("Catalización", listOf(Face.DENDRO, Face.ELECTRO), 1,
        "+1 al golpe. Campo catalítico. Tus próximos 2 golpes Electro o Dendro al rival en combate infligen +1. Retira 1 uso por golpe.")
)
