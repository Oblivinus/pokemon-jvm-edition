package pokemon.battle

import godot.annotation.Script
import godot.api.RefCounted
import godot.core.Dictionary
import godot.global.GD
import pokemon.PokemonObject
import pokemon.PokemonRes
import pokemon.util.PokeUtil
import pokemon.util.Storage

@Script
class Move : RefCounted() {

    companion object {
        @JvmStatic
        fun create(moveName: String): Move {
            val move = Move()
            val moveData = Storage.loadGetMove(moveName)
            if (moveData == null) {
                GD.printErr("Move not found: $moveName, using default move")
                return move
            }


            move.name = moveData.get("name", "Scratch") as String
            move.power = moveData.get("power", 40) as Int
            move.accuracy = moveData.get("accuracy", 100) as Int

            move.type = PokeUtil.parseEnum(moveData.get("type") as? String, PokemonRes.Type.NORMAL)
            move.category = PokeUtil.parseEnum(moveData.get("category") as? String, Category.PHYSICAL)

            return move
        }
    }

    enum class Category {PHYSICAL, SPECIAL;}

    var name: String = "Scratch"
    var type: PokemonRes.Type = PokemonRes.Type.NORMAL
    var power: Int = 40
    var accuracy: Int = 100
    var category: Category = Category.PHYSICAL
}
