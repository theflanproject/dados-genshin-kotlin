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

private val dispersibleElements = listOf(Face.CRYO, Face.HYDRO, Face.PYRO, Face.ELECTRO)

internal const val reactionInstructions =
    "Aplica la reacción al combinar el elemento nuevo con el que ya tiene aplicado el objetivo. Retira el elemento aplicado que reaccionó. Si tenía Cryo y Dendro a la vez, la reacción se resuelve primero con Cryo cuando sea compatible y Dendro permanece aplicado. Los aumentos de daño solo modifican el daño que causó la reacción: no añaden un golpe si no hubo daño. Salvo en Torbellino y Cristalización, el orden de los elementos no cambia la reacción."

private const val BONUS_TWO = "El daño que causa esta reacción aumenta en 2."
private const val BONUS_ONE = "El daño que causa esta reacción aumenta en 1."
private const val PENETRATING_DAMAGE =
    "$BONUS_ONE Si se activó al infligir daño, inflige además 1 pt. de Daño Penetrante a cada uno de los demás personajes del equipo del objetivo. El Daño Penetrante no aplica elemento ni consume escudos."

val basicReactions = listOf(
    Reaction("Derretido", listOf(Face.PYRO, Face.CRYO), 2, BONUS_TWO),
    Reaction("Vaporización", listOf(Face.PYRO, Face.HYDRO), 2, BONUS_TWO),
    Reaction("Sobrecarga", listOf(Face.PYRO, Face.ELECTRO), 2,
        "$BONUS_TWO Si el objetivo es el personaje en combate, su jugador cambia al siguiente personaje disponible en el orden de su equipo. Si el objetivo está en reserva, no hay cambio."),
    Reaction("Congelación", listOf(Face.CRYO, Face.HYDRO), 1,
        """
        $BONUS_ONE Coloca 1 contador de *Congelado* sobre el personaje afectado.

        *Congelado:* ese personaje no puede usar habilidades ni técnicas hasta el final de la ronda. Si antes recibe Daño Físico o Daño Pyro, aumenta ese daño en 2 y retira el contador. Si no se rompe antes, retíralo al finalizar la ronda. El jugador puede cambiar de personaje; el contador no se transfiere al nuevo personaje en combate.
        """.trimIndent()),
    Reaction("Torbellino", listOf(Face.ANEMO), 0,
        "Aplica Anemo a un personaje afectado por Cryo, Hydro, Pyro o Electro. El daño Anemo inicial no aumenta. Inflige 1 pt. de daño del elemento dispersado a cada uno de los demás personajes del equipo del objetivo. Este daño aplica su elemento y puede causar otras reacciones en esos personajes.",
        dispersibleElements),
    Reaction("Cristalización", listOf(Face.GEO), 1,
        """
        Aplica Geo a un personaje afectado por Cryo, Hydro, Pyro o Electro. $BONUS_ONE Añade 1 contador de *Escudo de Cristalización* a tu zona de combate (máx. 2).

        *Escudo de Cristalización:* cada contador absorbe 1 pt. de daño que recibiría tu personaje en combate; retira un contador por cada punto absorbido. El escudo permanece en tu campo y protege al nuevo personaje si cambias. No absorbe Daño Penetrante.
        """.trimIndent(), dispersibleElements),
    Reaction("Superconductor", listOf(Face.ELECTRO, Face.CRYO), 1, PENETRATING_DAMAGE),
    Reaction("Electrocargado", listOf(Face.ELECTRO, Face.HYDRO), 1, PENETRATING_DAMAGE),
    Reaction("Quemadura", listOf(Face.DENDRO, Face.PYRO), 1,
        """
        $BONUS_ONE Añade 1 contador de *Llama ardiente* a tu zona de invocaciones. Si ya tienes una, añade 1 uso a la misma invocación (máx. 2 usos).

        *Llama ardiente:* en la fase final, inflige 1 pt. de Daño Pyro al personaje en combate enemigo y consume 1 uso. Retira la invocación cuando se quede sin usos. El contador ocupa un espacio de invocación y puede verse afectado por cartas que modifican o retiran invocaciones.
        """.trimIndent()),
    Reaction("Florecimiento", listOf(Face.DENDRO, Face.HYDRO), 1,
        """
        $BONUS_ONE Coloca un contador de *Núcleo Dendro* en tu zona de combate con 1 uso. Si ya tienes uno, conserva 1 uso; no se acumula.

        *Núcleo Dendro:* cuando tu equipo inflija Daño Pyro o Electro al personaje en combate enemigo, aumenta ese daño en 2 y retira el contador. Un golpe a un personaje en reserva no consume este efecto.
        """.trimIndent()),
    Reaction("Catalización", listOf(Face.DENDRO, Face.ELECTRO), 1,
        """
        $BONUS_ONE Coloca un contador de *Campo catalítico* en tu zona de combate con 2 usos. Si ya tienes uno, vuelve a dejarlo en 2 usos; no se acumula.

        *Campo catalítico:* cuando tu equipo inflija Daño Electro o Dendro al personaje en combate enemigo, aumenta ese daño en 1 y consume 1 uso. Retira el contador al agotar sus usos. Un golpe a un personaje en reserva no consume este efecto.
        """.trimIndent())
)
