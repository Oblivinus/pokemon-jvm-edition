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

@Script
public class BattleControl extends Control {
    @Category(name = "Dependecies")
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

    public BattleControl() {}

    @Override
    public void _ready() {
        friendlyVisual = new PokemonVisual(baseFriendlyPanel);
        opponentVisual = new PokemonVisual(baseOpponentPanel);
        moveArrowTo(currentOption);
    }

    @Override
    public void _input(InputEvent event) {
        handleOptionInput(event);
        selectOption();
    }

    public void updateVisual(PokemonObject friendly, PokemonObject opponent) {
        friendlyVisual.updateInfo(friendly);
        opponentVisual.updateInfo(opponent);

        GD.print(friendlyVisual.panel.getName());
        friendlyVisual.sprite.setTexture(friendly.res.backSprite);
        opponentVisual.sprite.setTexture(opponent.res.frontSprite);
    }

    public void selectOption() {
        if (Input.isActionJustPressed("A")) {
            selectOption(currentOption);
        }
    }

    public void selectOption(String option) {
        GD.print("Option : %s".formatted(option));
    }

    public void moveArrowTo(String option) {
        if (!arrowValidPos.contains(option)) return;

        Vector2 newPos = arrowValidPos.get(option);
        selectionArrow.setPosition(newPos);
    }

    private void handleOptionInput(InputEvent event) {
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
