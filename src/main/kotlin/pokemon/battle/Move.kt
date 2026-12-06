package pokemon.battle

import godot.annotation.Script
import godot.api.RefCounted
import godot.global.GD
import pokemon.PokemonRes
import pokemon.util.PokeUtil
import pokemon.util.Storage
import java.util.Locale
import java.util.Locale.getDefault

@Script
class Move : RefCounted() {

    companion object {
        @JvmStatic
        fun create(moveName: String): Move {
            val moveNameLower = moveName.lowercase()
            val move = Move()
            val moveData = Storage.loadGetMove(moveNameLower)
            if (moveData == null) {
                GD.printErr("Move not found: $moveName, using default move")
                return move
            }


            move.name = moveData.get("name", "NamelessMove") as String
            move.power = (moveData.get("power", 40) as? Number)?.toInt() ?: 40
            move.accuracy = (moveData.get("accuracy", 100) as? Number)?.toInt() ?: 100
            move.maxPp = (moveData.get("pp", 10) as? Number)?.toInt() ?: 10
            move.pp = move.maxPp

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
    var maxPp: Int = 10
    var pp: Int = maxPp

    fun use() {
        pp -= 1
    }
}
