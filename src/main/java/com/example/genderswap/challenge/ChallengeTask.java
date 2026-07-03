package com.example.genderswap.challenge;

/**
 * A single task inside a challenge phase.
 *
 * @param id     unique id within the route (used for saving and /genderswap done)
 * @param name   description shown to the player
 * @param type   how the task is completed
 * @param target counter goal for counter-based tasks (kills, villager interactions)
 */
public record ChallengeTask(String id, String name, TaskType type, int target) {
	public ChallengeTask(String id, String name, TaskType type) {
		this(id, name, type, 1);
	}

	public enum TaskType {
		/** Player marks it done themselves via the clickable [Mark Done] button. */
		BUILD,
		/** Auto-tracked: kill hostile mobs. */
		KILL_HOSTILE,
		/** Auto-tracked: kill pillagers. */
		KILL_PILLAGER,
		/** Auto-tracked: right-click (talk to / trade with) villagers. */
		VILLAGER_INTERACT,
		/** Checked from inventory when progress is refreshed. */
		INVENTORY,
		/** Checked from equipped armor: full dyed leather outfit piece(s). */
		WEAR_DYED_LEATHER,
		/** Checked from nearby entities: a cat tamed by the player. */
		TAME_CAT
	}
}
