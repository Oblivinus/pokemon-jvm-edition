package pokemon.util

import godot.annotation.Script
import godot.api.RefCounted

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
    }
}
