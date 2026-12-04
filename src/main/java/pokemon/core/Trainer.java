package pokemon.core;

import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.Node;
import godot.core.VariantArray;
import godot.global.GD;
import pokemon.PokemonObject;
import pokemon.core.resource.TrainerPokemonRoster;

import java.util.ArrayList;

@Script
public class Trainer extends Node {
    public static Trainer trainer;

    @Export public VariantArray<TrainerPokemonRoster> rosters = new VariantArray<>(TrainerPokemonRoster.class);

    public Trainer() {}

    @Override
    public void _ready() {
        if (trainer == null) trainer = this;
    }

    public PokemonObject[] initRoster() {
        ArrayList<PokemonObject> result = new ArrayList<>();

        for (TrainerPokemonRoster _roster : rosters) {
            PokemonObject pokemon = PokemonObject.create(_roster.pokeName, _roster.lvl);
            pokemon.newMoveSet(_roster.moves);
            result.add(pokemon);
            addChild(pokemon);
        }

        return result.toArray(new PokemonObject[0]);
    }
}
