package com.example.genderswap.challenge;

import com.example.genderswap.challenge.ChallengeTask.TaskType;
import com.example.genderswap.data.Route;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Static definitions of every challenge phase for both routes. */
public final class Challenges {
	private Challenges() {
	}

	public static final List<ChallengePhase> GIRL_ROUTE = List.of(
			new ChallengePhase("New Routine", List.of(
					new ChallengeTask("bedroom", "Build a bedroom", TaskType.BUILD),
					new ChallengeTask("wardrobe", "Make a wardrobe/changing area", TaskType.BUILD),
					new ChallengeTask("mirror", "Craft a mirror using glass and blocks", TaskType.BUILD)
			), player -> {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 5 * 60 * 20, 0));
				give(player, new ItemStack(Items.COOKIE, 8));
				player.sendMessage(rewardText("Speed I for 5 minutes and 8 cookies"), false);
			}),
			new ChallengePhase("Confidence Day", List.of(
					new ChallengeTask("outfit", "Wear dyed leather armor as an outfit", TaskType.WEAR_DYED_LEATHER),
					new ChallengeTask("flowers", "Collect 10 flowers", TaskType.INVENTORY, 10),
					new ChallengeTask("villagers", "Talk/trade with villagers (3 times)", TaskType.VILLAGER_INTERACT, 3)
			), player -> {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 10 * 20, 0));
				give(player, new ItemStack(Items.GOLDEN_APPLE, 3));
				player.sendMessage(rewardText("Regeneration for 10 seconds and 3 golden apples"), false);
			}),
			new ChallengePhase("School/Social Phase", List.of(
					new ChallengeTask("classroom", "Build a classroom", TaskType.BUILD),
					new ChallengeTask("books", "Craft books and paper (3 books + 6 paper)", TaskType.INVENTORY),
					new ChallengeTask("help_villager", "Help or protect a villager", TaskType.BUILD)
			), player -> {
				give(player, named(Items.NETHER_STAR, 1, "Transformation Star"));
				player.sendMessage(rewardText("a special item: Transformation Star"), false);
			}),
			new ChallengePhase("Cute but Strong", List.of(
					new ChallengeTask("cat", "Tame a cat", TaskType.TAME_CAT),
					new ChallengeTask("kills", "Kill 5 hostile mobs", TaskType.KILL_HOSTILE, 5),
					new ChallengeTask("bow", "Craft a bow", TaskType.INVENTORY)
			), player -> {
				give(player, named(Items.BOW, 1, "Star Bow"));
				give(player, new ItemStack(Items.ARROW, 16));
				player.sendMessage(rewardText("a Star Bow and 16 arrows"), false);
			})
	);

	public static final List<ChallengePhase> BOY_ROUTE = List.of(
			new ChallengePhase("New Routine", List.of(
					new ChallengeTask("bedroom", "Build a bedroom", TaskType.BUILD),
					new ChallengeTask("work_area", "Make a gaming/work area", TaskType.BUILD),
					new ChallengeTask("tools", "Craft basic tools (pickaxe + axe)", TaskType.INVENTORY)
			), player -> {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 5 * 60 * 20, 0));
				give(player, new ItemStack(Items.BREAD, 8));
				player.sendMessage(rewardText("Haste I for 5 minutes and 8 bread"), false);
			}),
			new ChallengePhase("Confidence Day", List.of(
					new ChallengeTask("training_area", "Build a training area", TaskType.BUILD),
					new ChallengeTask("kills", "Defeat 10 hostile mobs", TaskType.KILL_HOSTILE, 10),
					new ChallengeTask("shield", "Craft a shield", TaskType.INVENTORY)
			), player -> {
				give(player, new ItemStack(Items.IRON_CHESTPLATE));
				give(player, new ItemStack(Items.GOLDEN_APPLE, 3));
				player.sendMessage(rewardText("an iron chestplate and 3 golden apples"), false);
			}),
			new ChallengePhase("School/Social Phase", List.of(
					new ChallengeTask("classroom", "Build a classroom or club room", TaskType.BUILD),
					new ChallengeTask("villagers", "Trade with villagers (3 times)", TaskType.VILLAGER_INTERACT, 3),
					new ChallengeTask("protect_village", "Protect a village", TaskType.BUILD)
			), player -> {
				give(player, named(Items.DIAMOND_SWORD, 1, "Protector Blade"));
				player.sendMessage(rewardText("a diamond sword: Protector Blade"), false);
			}),
			new ChallengePhase("Big Brother Quest", List.of(
					new ChallengeTask("trade", "Trade with a villager", TaskType.VILLAGER_INTERACT, 1),
					new ChallengeTask("pillager", "Defeat a pillager", TaskType.KILL_PILLAGER, 1),
					new ChallengeTask("safe_room", "Build a safe room with a bed, door, and torch", TaskType.BUILD)
			), player -> {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 5 * 60 * 20, 0));
				player.sendMessage(rewardText("Strength I for 5 minutes"), false);
			})
	);

	public static List<ChallengePhase> forRoute(Route route) {
		return route == Route.GIRL_ROUTE ? GIRL_ROUTE : BOY_ROUTE;
	}

	private static ItemStack named(Item item, int count, String name) {
		ItemStack stack = new ItemStack(item, count);
		stack.set(DataComponentTypes.CUSTOM_NAME,
				Text.literal(name).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD));
		return stack;
	}

	private static void give(ServerPlayerEntity player, ItemStack stack) {
		player.getInventory().offerOrDrop(stack);
	}

	private static Text rewardText(String description) {
		return Text.literal("Phase reward: " + description + "!").formatted(Formatting.GOLD);
	}
}
