package pokemon.core.resource;

import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.Resource;
import godot.core.VariantArray;

@Script
public class TrainerPokemonRoster extends Resource {

    @Export public String pokeName = "";
    @Export public int lvl = 0;
    @Export public VariantArray<String> moves = new VariantArray<>(String.class);

    public TrainerPokemonRoster() {}
}
