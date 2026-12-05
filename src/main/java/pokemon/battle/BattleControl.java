package pokemon.battle;

import godot.annotation.Category;
import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.*;
import godot.core.Dictionary;
import godot.core.NodePath;
import godot.core.Vector2;
import godot.global.GD;
import org.jetbrains.annotations.NotNull;
import pokemon.PokemonObject;

import java.lang.Object;
import java.util.function.Consumer;

@Script
public class BattleControl extends Control {
	@Category(name = "Dependecies")
	@Export public BattleEngine battleEngine;

	@Category(name = "UI")
	@Export public Panel baseFriendlyPanel;
	@Export public Panel baseOpponentPanel;
	@Export public Panel selectionArrow;

	@Export public Dictionary<String, Vector2> arrowValidPos = new Dictionary<>(String.class, Vector2.class);
	String[][] optionMapper ={
			{"FIGHT", "BAG"},
			{"POKEMON", "RUN"}
	};

	int optionMapperX = 0;
	int optionMapperY = 0;
	String currentOption = optionMapper[optionMapperY][optionMapperX];


	PokemonVisual friendlyVisual;
	PokemonVisual opponentVisual;

	Control mainDialogPanel;
	Label dialogLabel;

	FightDialog fightDialog;

	public BattleControl() {}

	@Override
	public void _ready() {
		mainDialogPanel = (Control) getNode(new NodePath("MainDialog")); assert mainDialogPanel != null;
		dialogLabel = (Label) mainDialogPanel.getNode(new NodePath("Dialog/Label"));

		fightDialog = new FightDialog(this, (Control) getNode( new NodePath("FightDialog") ) );

		friendlyVisual = new PokemonVisual(baseFriendlyPanel);
		opponentVisual = new PokemonVisual(baseOpponentPanel);
		moveArrowTo(currentOption);
	}

	@Override
	public void _input(InputEvent event) {
		handleOptionInput(event);
		selectOption();

		if (Dialog.current != null) Dialog.current._input(event);
	}

	@Override
	public void _process(double delta) {
		updateMainDialog();
	}

	public void updateMainDialog() {
		String dialogText = "What will\n%s do?";

		PokemonObject pokemon = battleEngine.getFriendlyPokemon();
		if (pokemon != null) {
			dialogLabel.setText(dialogText.formatted(pokemon.displayName));
		}
	}

	public void updateVisual(PokemonObject friendly, PokemonObject opponent) {
		friendlyVisual.updateInfo(friendly);
		opponentVisual.updateInfo(opponent);

		GD.print(friendlyVisual.panel.getName());
		friendlyVisual.sprite.setTexture(friendly.res.backSprite);
		opponentVisual.sprite.setTexture(opponent.res.frontSprite);
	}

	public void selectOption() {
		if (!Input.isActionJustPressed("A")) return;
		selectOption(currentOption);
	}

	public void selectOption(String option) {
		GD.print("Option : %s".formatted(option));

		if (option.equals("FIGHT")) {
			fightDialog.open();
		}
	}

	public void moveArrowTo(String option) {
		if (!arrowValidPos.contains(option)) return;

		Vector2 newPos = arrowValidPos.get(option);
		selectionArrow.setPosition(newPos);
	}

	private void handleOptionInput(InputEvent event) {
		if (Dialog.isDialogOpen()) {
			if (Input.isActionJustPressed("B")) Dialog.current.close();
			return; 
		}

		if (Input.isActionJustPressed("ui_down")) {
			optionMapperY = GD.wrapi(optionMapperY + 1, 0, 2);
		}

		if (Input.isActionJustPressed("ui_up")) {
			optionMapperY = GD.wrapi(optionMapperY - 1, 0, 2);
		}

		if (Input.isActionJustPressed("ui_right")) {
			optionMapperX = GD.wrapi(optionMapperX + 1, 0, 2);
		}

		if (Input.isActionJustPressed("ui_left")) {
			optionMapperX = GD.wrapi(optionMapperX - 1, 0, 2);
		}

		currentOption = optionMapper[optionMapperY][optionMapperX];
		moveArrowTo(currentOption);
	}
}

class PokemonVisual {
	public Panel panel;
	public Label nameLabel;
	public ProgressBar hp;
	public Sprite2D sprite;
	public Label lvl;

	public PokemonVisual(Panel panel) {
		this.panel = panel;
		nameLabel = (Label) this.panel.getNode(new NodePath("Name"));
		hp = (ProgressBar) this.panel.getNode(new NodePath("ProgressBar"));
		sprite = (Sprite2D) this.panel.getNode(new NodePath("Sprite2D"));
		lvl = (Label) this.panel.getNode(new NodePath("Lvl"));
	}

	public void updateInfo(PokemonObject pokemon) {
		nameLabel.setText(pokemon.displayName);
		hp.setMax(pokemon.maxHp);
		hp.setValue(pokemon.hp);
		lvl.setText("Lv%d".formatted(pokemon.lvl));
	}
}

class Dialog {
	static Dialog current;
	boolean active = false;

	static boolean isDialogOpen() {
		return current != null;
	};

	public void open() {
		active = true;
		current = this;
	}

	public void close() {
		active = false;
		current = null;
	}

	public void _input(InputEvent event) {
		if (!active) return;
	}
}

class FightDialog extends Dialog{
	Control controlParent;
	Control container;

	Label[] movesLabel = new Label[4];
	Panel arrow;

	public FightDialog(Control controlParent, Control container) {
		this.controlParent = controlParent;
		this.container = container;

		arrow = (Panel) container.getNode("Dialog/Arrow");
		movesLabel[0] = (Label) container.getNode("Dialog/Move1");
		movesLabel[1] = (Label) container.getNode("Dialog/Move2");
		movesLabel[2] = (Label) container.getNode("Dialog/Move3");
		movesLabel[3] = (Label) container.getNode("Dialog/Move4");
	}

	@Override
	public void open() {
		container.setVisible(true);
		super.open();
	}

	@Override
	public void close() {
		container.setVisible(false);
		super.close();
	}
}
