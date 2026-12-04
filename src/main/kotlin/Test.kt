import godot.annotation.Script
import godot.api.InputEvent
import godot.api.Node
import godot.global.GD

@Script
class Test : Node() {
    override fun _ready() {
    }

    override fun _unhandledInput(event: InputEvent) {
        //GD.print("Yes")
    }
}
