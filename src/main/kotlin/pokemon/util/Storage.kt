package pokemon.util

import godot.annotation.Script
import godot.api.FileAccess
import godot.api.JSON
import godot.api.RefCounted
import godot.core.Dictionary
import godot.global.GD
import pokemon.PokemonRes
import scala.annotation.meta.param

@Script
class Storage : RefCounted() {
    companion object {
        const val PATH: String = "res://pokemons/"
        const val MOVE_FILE: String = "res://pokemons/res/moves.json"

        private var movesCache: Dictionary<Any?, Any?>? = null

        @JvmStatic
        fun loadMoves(moveName: String = "Scratch"): Dictionary<Any?, Any?>? {
            movesCache?.let { return it }

            if (!FileAccess.fileExists(MOVE_FILE)) {
                GD.printErr("File not found: $MOVE_FILE")
                return null
            }

            val text = FileAccess.getFileAsString(MOVE_FILE)
            val parsed = JSON.parseString(text)

            @Suppress("UNCHECKED_CAST")
            val dict = parsed as? Dictionary<Any?, Any?>
            if (dict == null) {
                GD.printErr("moves.json is not a JSON object (Array Possibility)")
                return null
            }

            movesCache = dict
            return dict
        }

        @JvmStatic
        fun loadGetMove(moveName: String): Dictionary<Any?, Any?>? {
            val moves = loadMoves() ?: return null

            @Suppress("UNCHECKED_CAST")
            val entry = moves[moveName.lowercase()] as? Dictionary<Any?, Any?>
            if (entry == null) {
                GD.printErr("Move '$moveName' not found in moves.json")
                return null
            }

            return entry
        }
    }
}
