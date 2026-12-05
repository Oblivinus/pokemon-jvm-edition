package pokemon;

import godot.annotation.Emit;
import godot.annotation.Export;
import godot.annotation.Register;
import godot.annotation.Script;
import godot.api.Node;
import godot.core.Signal2;
import godot.core.VariantArray;
import godot.global.GD;
import org.jetbrains.annotations.NotNull;
import pokemon.battle.Move;

@Script
public class PokemonObject extends Node {
    static final int baseExp = 12;

    @Emit(parameters = {"currentHp", "value"})
    public final Signal2<Integer, Integer> healthChange = Signal2.create(this, "hpChanged");

    @Export public PokemonRes res;
    @Export public int hp = 0;
    @Export public int lvl = 1;
    @Export public int exp;
    public VariantArray<Move> moves = new VariantArray<>(Move.class);

    public String displayName = "";
    public int maxHp = 0;
    public int atk, def, spd;

    public PokemonObject() { moves.resize(4);}

    public PokemonObject init(PokemonRes pokeRes, int lvl) {
        this.res = pokeRes;
        this.lvl = lvl;
        displayName = this.res.pokemonName;

        recalculateStat();
        this.hp = this.maxHp;
        return this;
    }

    public static PokemonObject create(String name, int lvl, VariantArray<String> moves) {
        PokemonObject result = create(name, lvl);
        result.newMoveSet(moves);
        result.printPokemonInfo();

        return result;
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

    public void newMoveSet(VariantArray<String> moveNames) {
        moves.clear();
        int iterCount = Math.min(moveNames.getSize(), 4);

        for (int i = 0; i < iterCount; i++) {
            String moveStr = moveNames.get(i);
            Move thisMove = Move.create(moveStr);
            moves.append(thisMove);
        }

        if (moves.getSize() <= 0) {
            Move struggle = Move.create("struggle");
            moves.append(struggle);
        }
    }

    public void setMoveSet(int order, String moveName) {
        order = Math.max(0, Math.min(order, 3));
        Move moveObj = Move.create(moveName);

        if (order < moves.size()) {
            moves.set(order, moveObj);
        } else {
            moves.add(moveObj);
        }

        GD.print("%s move is created".formatted(moveObj.getName()));
    }

    public void forgetMoveSet(int order) {
        order = Math.max(0, Math.min(order, 3));

        if (order < moves.size()) {
            moves.removeAt(order);
        }

        GD.print("a move is now forgotten");
    }


    public void printPokemonInfo() {
        GD.print("--------------INFO------------------");
        GD.print("name: %s".formatted(displayName));
        for (Move move : moves) {
            GD.print("Move : %s".formatted(move.getName()));
            GD.print("  - %s".formatted(move.getType().toString() ) );
        }
        GD.print("--------------END------------------");
    }

    private int calculateStat(int base, int lvl) {
        return (2 * base * lvl)/100 + 5;
    }

    private int calculateHpStat(int base, int lvl) {
        return (2 * base * lvl)/100 + lvl + 10;
    }
}
