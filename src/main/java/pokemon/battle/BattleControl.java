package pokemon.battle;

import godot.annotation.Category;
import godot.annotation.Export;
import godot.annotation.Register;
import godot.annotation.Script;
import godot.api.*;
import godot.core.*;
import godot.extension.SignalConnector;
import godot.extension.SignalConnectors;
import godot.global.GD;
import pokemon.PokemonObject;
import pokemon.util.PokeUtil;
import scala.Int;

import java.util.ArrayList;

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

		fightDialog = new FightDialog(this, (Control) getNode( "FightDialog" ), battleEngine ); fightDialog.close();

		friendlyVisual = new PokemonVisual(baseFriendlyPanel);
		opponentVisual = new PokemonVisual(baseOpponentPanel);
		moveArrowTo(currentOption);

		new PokemonConnection(this);
	}

	@Override
	public void _input(InputEvent event) {
		boolean dialogWasOpen = Dialog.isDialogOpen();

		handleOptionInput(event);
		Dialog._inputStatic(event);
		if (!dialogWasOpen) selectOption();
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
		if (Dialog.isDialogOpen()) return;
		if (!Input.isActionJustPressed("A")) return;
		selectOption(currentOption);
	}

	public void selectOption(String option) {
		GD.print("Option : %s".formatted(option));

		if (option.equals("FIGHT")) {
			fightDialog.open(battleEngine.getFriendlyPokemon());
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

		Vector2i direction = PokeUtil.getInputDirection();
		optionMapperX = GD.wrapi(optionMapperX + direction.getX(), 0, 2);
		optionMapperY = GD.wrapi(optionMapperY + direction.getY(), 0, 2);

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

	public void setHpBar(PokemonObject pokemon) {
		float percentage = (pokemon.hp) / (float) pokemon.maxHp;
		int value = (int) (hp.getMax() * percentage);

		hp.setValue(value);
	}
}

class PokemonConnection {
	public BattleControl battleControl;

	public PokemonObject friendly;
	public PokemonObject opponent;

	ArrayList<SignalConnector> friendlyConnections = new ArrayList<>();
	ArrayList<SignalConnector> opponentConnections = new ArrayList<>();

	public PokemonConnection(BattleControl battleControl) {
		this.battleControl = battleControl;

		SignalConnectors.connectLambda1(
				this.battleControl.battleEngine.getFriendlySwitch(),
				PokemonObject.class,
				this::connectFriendly
		);

		SignalConnectors.connectLambda1(
				this.battleControl.battleEngine.getOpponentSwitch(),
				PokemonObject.class,
				this::connectOpponent
		);
	}

	public void connectFriendly(PokemonObject pokemon) {
		disconnectFriendly(pokemon);
		friendly = pokemon;
	}

	public void connectOpponent(PokemonObject pokemon) {
		disconnectOpponent(pokemon);
		opponent = pokemon;

		SignalConnector hpConn = SignalConnectors.connectLambda2(
				opponent.hpChange,
				Integer.class,
				Integer.class,
				(current, delta) -> battleControl.opponentVisual.setHpBar(opponent)
		);

		SignalConnector faintedConn =SignalConnectors.connectLambda0(
				opponent.fainted,
				() -> GD.print("%s fainted".formatted(opponent.displayName))
		);

		opponentConnections.add(hpConn);
		opponentConnections.add(faintedConn);
	}

	public void disconnectFriendly(PokemonObject pokemon) {

	}

	public void disconnectOpponent(PokemonObject pokemon) {
		if (opponentConnections.isEmpty()) return;

		for (SignalConnector connector : opponentConnections ) {
			connector.disconnect();
		}

		opponentConnections.clear();
	}
}

class Dialog {
	static Dialog current;
	boolean active = false;

	static boolean isDialogOpen() {
		return current != null;
	};

	static void _inputStatic(InputEvent event) {
		if (isDialogOpen() && current.active) current._input(event);
	}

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

	static public Vector2i indexToCoords(int index, int COLUMNS) {
		return new Vector2i(index % COLUMNS, index / COLUMNS);
	}

	static public int coordsToIndex(Vector2i coords, int COLUMNS) {
		return coords.getY() * COLUMNS + coords.getX();
	}
}

class FightDialog extends Dialog{
	private static final int COLUMNS = 2;
	private static final int ROWS = 2;

	BattleEngine engine;

	Control controlParent;
	Control container;

	Label pp;
	Label type;
	Label[] movesLabel = new Label[4];
	Panel arrow;

	VariantArray<Move> movesMap = new VariantArray<>(Move.class);
	Move selectedMove;
	Vector2i optionCoords = new Vector2i(0,0);
	Vector2 minPos = new Vector2(9, 9);
	Vector2 step = new Vector2(79, 26);

	public FightDialog(Control controlParent, Control container, BattleEngine engine) {
		this.engine = engine;
		this.controlParent = controlParent;
		this.container = container;

		movesMap.resize(4);
		arrow = (Panel) container.getNode("Dialog/Arrow");
		pp = (Label) container.getNode("Info/PpValue");
		type = (Label) container.getNode("Info/Type");
		movesLabel[0] = (Label) container.getNode("Dialog/Move1");
		movesLabel[1] = (Label) container.getNode("Dialog/Move2");
		movesLabel[2] = (Label) container.getNode("Dialog/Move3");
		movesLabel[3] = (Label) container.getNode("Dialog/Move4");
	}


	public void open(PokemonObject pokemon) {
		if (!pokemon.canFight()) {
			confirm();
			return;
		}

		super.open();
		container.setVisible(true);
		showMove(pokemon);
		selectMoveAt(0);
	}

	@Override
	public void close() {
		super.close();
		container.setVisible(false);
	}

	public void confirm() {
		if (selectedMove == null) return;
		engine.friendlyFight(selectedMove);
		close();
	}

	@Override
	public void _input(InputEvent event) {
		if (Input.isActionJustPressed("A")) {
			confirm();
			return;
		}

		Vector2i input = PokeUtil.getInputDirection();
		if (input.equals(Vector2i.Companion.getZERO())) return;

		int x = GD.wrapi(optionCoords.getX() + input.getX(), 0, COLUMNS);
		int y = GD.wrapi(optionCoords.getY() + input.getY(), 0, ROWS);

		int index = y * COLUMNS + x;
		if (movesMap.get(index) == null) return;

		selectMoveAt(index);
	}

	public void selectMoveAt(int index) {
		Move move = movesMap.get(index);
		pp.setText("%d/%d".formatted(move.getPp(), move.getMaxPp()));
		type.setText( "Type/%s".formatted( move.getType().toString() ) );
		selectedMove = move;

		optionCoords = Dialog.indexToCoords(index, COLUMNS);

		// Move arrow
		Vector2 pos = movesLabel[index].getPosition();
		arrow.setPosition(new Vector2(pos.getX() - 5, pos.getY()));
	}

	public void showMove(PokemonObject pokemon) {
		//pokemon.printPokemonInfo();
		for(int i = 0; i < 4; i++) {
			if (i < pokemon.moves.getSize()) {
				Move currentMove = pokemon.moves.get(i);
				movesMap.set(i, currentMove);
			}
		}

		for(int i = 0; i < 4; i++) {
		   Move moveFromMap = movesMap.get(i);
		   if (moveFromMap == null) {
			   movesLabel[i].setText("");
		   } else {
			   movesLabel[i].setText(moveFromMap.getName());
		   }
		}
	}
}
