package pokemon.battle

import godot.annotation.Export
import godot.annotation.Script
import godot.api.Node
import godot.core.VariantArray
import godot.core.signal1
import godot.core.variantArrayOf
import godot.global.GD
import pokemon.PokemonObject
import pokemon.core.GameManager

@Script
class BattleEngine : Node() {

	@Export var battleControl: BattleControl? = null

	val friendlySwitch by signal1<PokemonObject>()
	val opponentSwitch by signal1<PokemonObject>()

	var friendlyRoster: VariantArray<PokemonObject> = VariantArray()
	var opponentRoster: VariantArray<PokemonObject> = VariantArray()

	var friendlyPokemon: PokemonObject? = null
		set(value) {
			field = value
			if (value != null) friendlySwitch.emit(value)
		}
	var opponentPokemon: PokemonObject? = null
		set(value) {
			field = value
			if (value != null) opponentSwitch.emit(value)
		}

	override fun _ready() {
		setRoster(
			GameManager.instance.playerTrainer.activeRoster,
			variantArrayOf(PokemonObject.create("Bulbasaur", 10))
		)
	}

	fun friendlyFight(move: Move?) {
		var thisMove: Move? = move
		if (move == null) {
			thisMove = Move.create("Struggle")
			GD.print("${friendlyPokemon?.displayName} has no move left.")
		}

		assert(thisMove != null && friendlyPokemon != null && opponentPokemon  != null)

		move?.use()
		val dmg: Int = calculateDmg(thisMove, friendlyPokemon, opponentPokemon)
		GD.print("${friendlyPokemon?.displayName} used ${thisMove?.name}!")
		GD.print("${opponentPokemon?.displayName} Hp: ${opponentPokemon?.hp}/${opponentPokemon?.maxHp}")

		opponentPokemon?.hurt(dmg)
	}

	fun setRoster(fRoster: VariantArray<PokemonObject>, eRoster: VariantArray<PokemonObject>) {
		if (fRoster.isEmpty() || eRoster.isEmpty()) {
			GD.pushError("Roster not valid, must have more than 0 pokemon")
			return
		}

		friendlyRoster = fRoster
		opponentRoster = eRoster

		friendlyPokemon = friendlyRoster[0]
		opponentPokemon = opponentRoster[0]

		updateVisual()
	}

	fun updateVisual() {
		battleControl?.updateVisual(friendlyPokemon, opponentPokemon)
	}

	fun calculateDmg(move: Move?, attacker: PokemonObject?, defender: PokemonObject?): Int {
		val lvlFactor = ( (2 * (attacker?.lvl ?: 1)) / 5 ) + 5
		val step2 = lvlFactor * (move?.power ?: 10)
		val step3 = step2 * (attacker?.atk ?: 10)
		val step4 = step3/ (defender?.def ?: 10)
		val step5 = step4/50
		val step6 = step5 + 2

		return step6
	}
}
