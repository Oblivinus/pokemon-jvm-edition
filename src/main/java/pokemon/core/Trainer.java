package pokemon.core;

import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.Node;
import godot.core.VariantArray;
import pokemon.PokemonObject;
import pokemon.core.resource.TrainerPokemonRoster;

import java.util.ArrayList;

@Script
public class Trainer extends Node {
    public static Trainer trainer;

    @Export public VariantArray<TrainerPokemonRoster> rosters = new VariantArray<>(TrainerPokemonRoster.class);

    public VariantArray<PokemonObject> activeRoster = new VariantArray<>(PokemonObject.class);

    public Trainer() {}

    @Override
    public void _ready() {
        initRoster();
    }

    public VariantArray<PokemonObject> initRoster() {
        VariantArray<PokemonObject> result = new VariantArray<>(PokemonObject.class);

        for (TrainerPokemonRoster _roster : rosters) {
            PokemonObject pokemon = PokemonObject.create(_roster.pokeName, _roster.lvl, _roster.moves);
            result.append(pokemon);
            addChild(pokemon);
        }

        activeRoster = result;
        return activeRoster;
    }
}
