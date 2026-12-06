package pokemon.util

import godot.annotation.Script
import godot.api.Input
import godot.api.RefCounted
import godot.core.Vector2
import godot.core.Vector2i
import godot.global.GD

@Script
class PokeUtil : RefCounted() {
    companion object {
        @JvmStatic
        inline fun <reified T: Enum<T>> parseEnum(value: String?, default: T): T {
            if (value == null) return default

            for (entry in enumValues<T>()) {
                if (entry.name.equals(value, ignoreCase = true)) {
                    return entry
                }
            }

            return default
        }

        @JvmStatic
        fun getInputDirection(): Vector2i {
            val input: Vector2 = Input.getVector("ui_left", "ui_right", "ui_up", "ui_down")

            return if ( GD.abs(input.x) > GD.abs(input.y) ) {
                Vector2i(GD.sign(input.x), 0)
            } else {
                Vector2i(0, GD.sign(input.y))
            }
        }
    }
}
