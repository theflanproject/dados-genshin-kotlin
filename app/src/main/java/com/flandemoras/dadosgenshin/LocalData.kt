package com.flandemoras.dadosgenshin

import android.content.Context

fun loadFoods(context: Context): List<Food> =
    context.assets.open("foods.tsv").bufferedReader().useLines { lines ->
        lines.map { line ->
            val (id, name) = line.split('\t', limit = 2)
            Food(id.toInt(), name)
        }.toList()
    }

data class Reaction(val name: String, val elements: String, val effect: String)

val basicReactions = listOf(
    Reaction("Derretido / Vaporización", "Pyro + Cryo / Hydro", "+2 al golpe."),
    Reaction("Sobrecarga", "Pyro + Electro", "+2 al golpe. Si el rival golpeado está en combate, cámbialo al siguiente."),
    Reaction("Superconductor / Electrocargado", "Electro + Cryo / Hydro",
        "+1 al golpe y 1 de Daño Penetrante a los demás personajes de ese equipo."),
    Reaction("Congelación", "Cryo + Hydro",
        "+1 al golpe. El objetivo no puede usar habilidades hasta el fin de ronda. Si antes recibe daño Físico o Pyro, ese golpe gana +2 y descongela."),
    Reaction("Torbellino", "Anemo sobre Pyro, Hydro, Electro o Cryo",
        "1 de daño del elemento dispersado a los demás personajes de ese equipo. El golpe inicial conserva su daño base."),
    Reaction("Cristalización", "Geo sobre Pyro, Hydro, Electro o Cryo",
        "+1 al golpe. Da 1 de escudo a tu equipo para tu personaje en combate (máx. 2)."),
    Reaction("Quemadura", "Dendro + Pyro",
        "+1 al golpe. Invoca Llama ardiente. En la fase final inflige 1 Pyro. Empieza con 1 uso (máx. 2 acumulados)."),
    Reaction("Florecimiento", "Dendro + Hydro",
        "+1 al golpe. Núcleo Dendro. Tu próximo golpe Pyro o Electro al rival en combate inflige +2. Un uso."),
    Reaction("Catalización", "Dendro + Electro",
        "+1 al golpe. Campo catalítico. Tus próximos 2 golpes Electro o Dendro al rival en combate infligen +1. Retira 1 uso por golpe.")
)
