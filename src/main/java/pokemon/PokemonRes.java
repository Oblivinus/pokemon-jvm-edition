package pokemon;

import godot.annotation.Export;
import godot.annotation.Script;
import godot.api.AtlasTexture;
import godot.api.Resource;
import godot.api.ResourceLoader;
import godot.api.Texture2D;
import godot.core.Rect2;
import godot.global.GD;

@Script
public class PokemonRes extends Resource {
    public enum Type {
        NONE,
        FIRE,
        WATER,
        GRASS,
        NORMAL,
    }

    static String defaultSpritePath = "res://assets/battles/all_pokemon.png";
    static Texture2D texture = (Texture2D) GD.load(defaultSpritePath);


    @Export
    public AtlasTexture backSprite = createDefaultAtlas();
    @Export
    public AtlasTexture frontSprite = createDefaultAtlas();

    @Export public String pokemonName = "Missingno";
    @Export public int baseHp;
    @Export public int baseAtk;
    @Export public int baseDef;
    @Export public int baseSpd;

    @Export public Type type1 = Type.NORMAL;
    @Export public  Type type2 = Type.NONE;

    public PokemonRes() {}

    static public PokemonRes getRes(String name) {
        String path = "res://pokemons/" + name + ".tres";

        if (!ResourceLoader.exists(path)) {
            throw new RuntimeException("Pokemon does not exist: " + name);
        }

        Resource loaded = ResourceLoader.load(path);

        if (loaded instanceof PokemonRes res) {
            return res;
        }

        throw new RuntimeException("Loaded " + path + " but it is "
                + (loaded == null ? "null" : loaded.getClass().getName())
                + ", not pokemon.PokemonRes");
    }

    private static AtlasTexture createDefaultAtlas() {
        AtlasTexture atlasTex = new AtlasTexture();
        atlasTex.setAtlas((Texture2D) ResourceLoader.load(defaultSpritePath, "", ResourceLoader.CacheMode.REUSE));
        atlasTex.setRegion(new Rect2(0.0, 0.0, 0.0, 0.0));
        return atlasTex;
    }
}
