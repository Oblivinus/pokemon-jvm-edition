package pokemon.core;

import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.Node;

@Script
public class GameManager extends Node {

	public static GameManager instance;

	@Export public Trainer playerTrainer;

	public GameManager() {}

	@Override
	public void _ready() {
		if (instance == null) instance = this;
	}


}
