package pokemon.util

import godot.annotation.Script
import godot.api.RefCounted
import godot.core.Dictionary
import godot.global.GD
import pokemon.PokemonRes

@Script
class Storage : RefCounted() {
    companion object {
        const val PATH: String = "res://pokemons/"
        const val MOVE_FILE: String = "moves.json"

        @JvmStatic
        fun loadGetMove(moveName: String = "Scratch"): Dictionary<String, Any>? {
            var result: Dictionary<String, Any>? = Dictionary()

            return result
        }
    }
}
