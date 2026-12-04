package pokemon;

import godot.annotation.Emit;
import godot.annotation.Export;
import godot.annotation.Register;
import godot.annotation.Script;
import godot.api.Node;
import godot.core.Signal2;
import godot.core.VariantArray;
import godot.global.GD;

import java.util.Arrays;
import java.util.List;

@Script
public class PokemonObject extends Node {
    static final int baseExp = 12;

    @Emit(parameters = {"currentHp", "value"})
    public final Signal2<Integer, Integer> healthChange = Signal2.create(this, "hpChanged");

    @Export public PokemonRes res;
    @Export public int hp = 0;
    @Export public int lvl = 1;
    @Export public int exp;
    @Export public VariantArray<String> moves = new VariantArray<>(String.class);

    public String displayName = "";
    public int maxHp = 0;
    public int atk, def, spd;

    public PokemonObject() {}

    public PokemonObject init(PokemonRes pokeRes, int lvl) {
        this.res = pokeRes;
        this.lvl = lvl;
        displayName = this.res.pokemonName;

        recalculateStat();
        this.hp = this.maxHp;
        return this;
    }

    public static PokemonObject create(String name, int lvl) {
        return new PokemonObject().init(PokemonRes.getRes(name), lvl);
    }

    @Override
    public void _ready() {
    }

    @Register
    public void recalculateStat() {
        maxHp = calculateHpStat(res.baseHp, lvl);
        atk = calculateStat(res.baseAtk, lvl);
        def = calculateStat(res.baseDef, lvl);
        spd = calculateStat(res.baseSpd, lvl);
    }

    @Register
    public void hurt(int damage) {
        changeHp(hp - damage);
    }

    public void changeHp(int value) {
        value = (int) GD.clamp(value, 0, maxHp);
        hp = value;
        hp = (int) GD.clamp(hp, 0, maxHp);

        healthChange.emit(hp, value);
    }

    public void newMoveSet(VariantArray<String> moves) {
       this.moves = moves;
        //GD.print(this.moves.stream().toList());
    }

    private int calculateStat(int base, int lvl) {
        return (2 * base * lvl)/100 + 5;
    }

    private int calculateHpStat(int base, int lvl) {
        return (2 * base * lvl)/100 + lvl + 10;
    }
}
