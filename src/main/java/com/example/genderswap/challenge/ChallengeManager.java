package com.example.genderswap.challenge;

import com.example.genderswap.data.PlayerData;
import com.example.genderswap.data.PlayerDataManager;
import com.example.genderswap.data.Route;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;

import java.util.List;

/**
 * Core logic: the starting menu, the swapped-route transformation,
 * challenge progress tracking and phase rewards.
 */
public final class ChallengeManager {
	private ChallengeManager() {
	}

	// ------------------------------------------------------------------
	// Start menu + choosing
	// ------------------------------------------------------------------

	public static void sendStartMenu(ServerPlayerEntity player) {
		player.sendMessage(Text.literal("Choose your starting gender:").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
		MutableText menu = Text.empty()
				.append(button("[Boy]", "genderswap choose boy", Formatting.AQUA))
				.append(Text.literal(" "))
				.append(button("[Girl]", "genderswap choose girl", Formatting.LIGHT_PURPLE))
				.append(Text.literal(" "))
				.append(button("[Random]", "genderswap choose random", Formatting.YELLOW));
		player.sendMessage(menu, false);
	}

	private static MutableText button(String label, String command, Formatting color) {
		return Text.literal(label).styled(style -> style
				.withColor(color)
				.withBold(true)
				.withClickEvent(new ClickEvent.RunCommand(command))
				.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to choose!"))));
	}

	/**
	 * Handles the starting choice. The twist: whatever the player picks,
	 * they are transformed into the OPPOSITE route.
	 */
	public static void choose(ServerPlayerEntity player, String choice) {
		PlayerData data = PlayerDataManager.get(player);
		if (data.hasChosen()) {
			player.sendMessage(Text.literal("You already transformed! An admin can reset you with /genderswap reset.")
					.formatted(Formatting.RED), false);
			return;
		}

		Route picked;
		boolean random = false;
		switch (choice.toLowerCase()) {
			case "boy" -> picked = Route.BOY_ROUTE;
			case "girl" -> picked = Route.GIRL_ROUTE;
			default -> {
				picked = Random.create().nextBoolean() ? Route.BOY_ROUTE : Route.GIRL_ROUTE;
				random = true;
			}
		}

		Route transformed = picked.opposite();
		data.resetProgress();
		data.setRoute(transformed);
		PlayerDataManager.markDirty();

		if (random) {
			player.sendMessage(Text.literal("You rolled " + picked.getDisplayName()
							+ "... but you transformed into " + transformed.getDisplayName() + "!")
					.formatted(Formatting.GOLD), false);
		} else {
			player.sendMessage(Text.literal("You picked " + picked.getDisplayName()
							+ "... but you transformed into " + transformed.getDisplayName() + "!")
					.formatted(Formatting.GOLD), false);
		}

		TransformationHelper.playTransformation(player, "You are now on the " + routeName(transformed) + "!");
		sendProgressSummary(player);
	}

	/** Switches to the opposite route (Transformation Serum / admin set). */
	public static void switchRoute(ServerPlayerEntity player) {
		PlayerData data = PlayerDataManager.get(player);
		Route current = data.getRoute();
		Route next = current == null ? Route.GIRL_ROUTE : current.opposite();
		data.setRoute(next);
		data.resetProgress();
		PlayerDataManager.markDirty();

		TransformationHelper.playTransformation(player, "You switched to the " + routeName(next) + "!");
		player.sendMessage(Text.literal("Your challenge progress was reset for your new route.")
				.formatted(Formatting.YELLOW), false);
		sendProgressSummary(player);
	}

	private static String routeName(Route route) {
		return route.getDisplayName() + " route";
	}

	// ------------------------------------------------------------------
	// Progress display
	// ------------------------------------------------------------------

	public static void sendProgressSummary(ServerPlayerEntity player) {
		PlayerData data = PlayerDataManager.get(player);
		if (!data.hasChosen()) {
			return;
		}
		refreshChecks(player, data);

		Route route = data.getRoute();
		List<ChallengePhase> phases = Challenges.forRoute(route);
		player.sendMessage(Text.literal("=== " + routeName(route) + " ===").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);

		if (data.getPhase() >= phases.size()) {
			player.sendMessage(Text.literal("All phases complete — you finished the challenge!").formatted(Formatting.GOLD), false);
			return;
		}

		ChallengePhase phase = phases.get(data.getPhase());
		player.sendMessage(Text.literal("Phase " + (data.getPhase() + 1) + "/" + phases.size() + ": " + phase.name())
				.formatted(Formatting.AQUA), false);

		for (ChallengeTask task : phase.tasks()) {
			boolean done = data.getCompletedTasks().contains(task.id());
			MutableText line = Text.literal(done ? " [DONE] " : " [    ] ")
					.formatted(done ? Formatting.GREEN : Formatting.GRAY)
					.append(Text.literal(task.name()).formatted(done ? Formatting.GREEN : Formatting.WHITE));
			if (!done && task.type() == ChallengeTask.TaskType.BUILD) {
				line.append(Text.literal(" [Mark Done]").styled(style -> style
						.withColor(Formatting.YELLOW)
						.withClickEvent(new ClickEvent.RunCommand("genderswap done " + task.id()))
						.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click when you have built this!")))));
			}
			if (!done && (task.type() == ChallengeTask.TaskType.KILL_HOSTILE
					|| task.type() == ChallengeTask.TaskType.KILL_PILLAGER
					|| task.type() == ChallengeTask.TaskType.VILLAGER_INTERACT)) {
				int count = data.getCounters().getOrDefault(task.id(), 0);
				line.append(Text.literal(" (" + count + "/" + task.target() + ")").formatted(Formatting.GRAY));
			}
			player.sendMessage(line, false);
		}
		player.sendMessage(Text.literal("Use /genderswap progress to refresh this list.").formatted(Formatting.DARK_GRAY), false);
	}

	// ------------------------------------------------------------------
	// Task completion
	// ------------------------------------------------------------------

	public static void markBuildDone(ServerPlayerEntity player, String taskId) {
		PlayerData data = PlayerDataManager.get(player);
		ChallengePhase phase = currentPhase(data);
		if (phase == null) {
			return;
		}
		for (ChallengeTask task : phase.tasks()) {
			if (task.id().equals(taskId) && task.type() == ChallengeTask.TaskType.BUILD) {
				completeTask(player, data, task);
				return;
			}
		}
		player.sendMessage(Text.literal("That task is not part of your current phase.").formatted(Formatting.RED), false);
	}

	public static void onHostileKilled(ServerPlayerEntity player, LivingEntity victim) {
		PlayerData data = PlayerDataManager.get(player);
		ChallengePhase phase = currentPhase(data);
		if (phase == null) {
			return;
		}
		for (ChallengeTask task : phase.tasks()) {
			if (data.getCompletedTasks().contains(task.id())) {
				continue;
			}
			boolean matches = task.type() == ChallengeTask.TaskType.KILL_HOSTILE
					|| (task.type() == ChallengeTask.TaskType.KILL_PILLAGER && victim instanceof PillagerEntity);
			if (matches) {
				bumpCounter(player, data, task);
			}
		}
	}

	public static void onVillagerInteract(ServerPlayerEntity player) {
		PlayerData data = PlayerDataManager.get(player);
		ChallengePhase phase = currentPhase(data);
		if (phase == null) {
			return;
		}
		for (ChallengeTask task : phase.tasks()) {
			if (!data.getCompletedTasks().contains(task.id())
					&& task.type() == ChallengeTask.TaskType.VILLAGER_INTERACT) {
				bumpCounter(player, data, task);
			}
		}
	}

	private static void bumpCounter(ServerPlayerEntity player, PlayerData data, ChallengeTask task) {
		int count = data.incrementCounter(task.id());
		if (count >= task.target()) {
			completeTask(player, data, task);
		} else {
			player.sendMessage(Text.literal(task.name() + ": " + count + "/" + task.target())
					.formatted(Formatting.YELLOW), false);
			PlayerDataManager.markDirty();
		}
	}

	/** Re-checks inventory/equipment/nearby-entity tasks. */
	private static void refreshChecks(ServerPlayerEntity player, PlayerData data) {
		ChallengePhase phase = currentPhase(data);
		if (phase == null) {
			return;
		}
		for (ChallengeTask task : phase.tasks()) {
			if (data.getCompletedTasks().contains(task.id())) {
				continue;
			}
			boolean done = switch (task.type()) {
				case INVENTORY -> checkInventoryTask(player, task.id());
				case WEAR_DYED_LEATHER -> checkDyedLeatherOutfit(player);
				case TAME_CAT -> checkTamedCat(player);
				default -> false;
			};
			if (done) {
				completeTask(player, data, task);
			}
		}
	}

	private static boolean checkInventoryTask(ServerPlayerEntity player, String taskId) {
		return switch (taskId) {
			case "flowers" -> countInventory(player, stack -> stack.isIn(ItemTags.FLOWERS)) >= 10;
			case "books" -> countInventory(player, stack -> stack.isOf(Items.BOOK)) >= 3
					&& countInventory(player, stack -> stack.isOf(Items.PAPER)) >= 6;
			case "bow" -> countInventory(player, stack -> stack.isOf(Items.BOW)) >= 1;
			case "shield" -> countInventory(player, stack -> stack.isOf(Items.SHIELD)) >= 1;
			case "tools" -> countInventory(player, stack -> stack.isIn(ItemTags.PICKAXES)) >= 1
					&& countInventory(player, stack -> stack.isIn(ItemTags.AXES)) >= 1;
			default -> false;
		};
	}

	private static int countInventory(ServerPlayerEntity player, java.util.function.Predicate<ItemStack> predicate) {
		int total = 0;
		for (int slot = 0; slot < player.getInventory().size(); slot++) {
			ItemStack stack = player.getInventory().getStack(slot);
			if (!stack.isEmpty() && predicate.test(stack)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	private static boolean checkDyedLeatherOutfit(ServerPlayerEntity player) {
		int dyedPieces = 0;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
				continue;
			}
			ItemStack stack = player.getEquippedStack(slot);
			if (!stack.isEmpty()
					&& stack.isIn(ItemTags.DYEABLE)
					&& stack.contains(DataComponentTypes.DYED_COLOR)) {
				dyedPieces++;
			}
		}
		return dyedPieces >= 2;
	}

	private static boolean checkTamedCat(ServerPlayerEntity player) {
		List<CatEntity> cats = player.getEntityWorld().getEntitiesByClass(CatEntity.class,
				Box.of(player.getEntityPos(), 64, 64, 64),
				cat -> cat.isTamed() && cat.isOwner(player));
		return !cats.isEmpty();
	}

	private static void completeTask(ServerPlayerEntity player, PlayerData data, ChallengeTask task) {
		if (!data.getCompletedTasks().add(task.id())) {
			return;
		}
		player.sendMessage(Text.literal("Task complete: " + task.name() + "!").formatted(Formatting.GREEN), false);
		PlayerDataManager.markDirty();
		checkPhaseCompletion(player, data);
	}

	private static void checkPhaseCompletion(ServerPlayerEntity player, PlayerData data) {
		ChallengePhase phase = currentPhase(data);
		if (phase == null) {
			return;
		}
		for (ChallengeTask task : phase.tasks()) {
			if (!data.getCompletedTasks().contains(task.id())) {
				return;
			}
		}

		player.sendMessage(Text.literal("Phase complete: " + phase.name() + "!").formatted(Formatting.GOLD, Formatting.BOLD), false);
		phase.reward().accept(player);

		data.setPhase(data.getPhase() + 1);
		data.getCompletedTasks().clear();
		data.getCounters().clear();
		PlayerDataManager.markDirty();

		List<ChallengePhase> phases = Challenges.forRoute(data.getRoute());
		if (data.getPhase() >= phases.size()) {
			player.sendMessage(Text.literal("You finished every phase of the challenge. Congratulations!")
					.formatted(Formatting.GOLD, Formatting.BOLD), false);
		} else {
			sendProgressSummary(player);
		}
	}

	private static ChallengePhase currentPhase(PlayerData data) {
		if (!data.hasChosen()) {
			return null;
		}
		List<ChallengePhase> phases = Challenges.forRoute(data.getRoute());
		return data.getPhase() < phases.size() ? phases.get(data.getPhase()) : null;
	}
}
