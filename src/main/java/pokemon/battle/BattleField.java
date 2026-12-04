package pokemon.battle;

import godot.annotation.Emit;
import godot.annotation.Export;
import godot.annotation.Register;
import godot.annotation.Script;
import godot.api.Node;
import godot.core.Signal1;
import pokemon.PokemonObject;
import pokemon.core.GameManager;

import java.util.ArrayList;
import java.util.List;

@Script
public class BattleField extends Node {

    @Emit(parameters = {"NewPokemon"} )
    public final Signal1<PokemonObject> friendlyPokemonChange = Signal1.create(this, "friendlyPokemonChange");
    @Emit(parameters = {"NewPokemon"} )
    public final Signal1<PokemonObject> opponentPokemonChange = Signal1.create(this, "opponentPokemonChange");

    @Export public BattleControl control;

    public ArrayList<PokemonObject> friendlyRoster = new ArrayList<>();
    public ArrayList<PokemonObject> opponentRoster = new ArrayList<>();

    public PokemonObject friendly;
    public PokemonObject opponent;

    public BattleField() {}

    @Override
    public void _ready() {
        setRoster(
                GameManager.instance.playerTrainer.initRoster(),
                new PokemonObject[] { PokemonObject.create("Charmender", 10) }
        );
    }

    public void setRoster(PokemonObject[] fRoster, PokemonObject[] oRoster) {
        friendlyRoster.addAll(List.of(fRoster));
        opponentRoster.addAll(List.of(oRoster));

        setFriendly(friendlyRoster.get(0));
        setOpponent(opponentRoster.get(0));

        updateVisual();
    }

    @Register
    public void updateVisual() {
       control.updateVisual(friendly, opponent);
    }

    public void setFriendly(PokemonObject pokemon) {
        friendly = pokemon;
        friendlyPokemonChange.emit(pokemon);
    }

    public void setOpponent(PokemonObject pokemon) {
        opponent = pokemon;
        opponentPokemonChange.emit(pokemon);
    }
}
