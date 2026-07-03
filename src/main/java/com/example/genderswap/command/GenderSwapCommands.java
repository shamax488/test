package com.example.genderswap.command;

import com.example.genderswap.challenge.ChallengeManager;
import com.example.genderswap.data.PlayerData;
import com.example.genderswap.data.PlayerDataManager;
import com.example.genderswap.data.Route;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * /genderswap commands.
 *
 * Player commands:
 *   /genderswap choose <boy|girl|random>  (used by the clickable menu)
 *   /genderswap progress                  (show current phase and tasks)
 *   /genderswap done <task>               (mark a build task as finished)
 *
 * Admin commands (permission level 2):
 *   /genderswap reset <player>
 *   /genderswap set <player> <boy_route|girl_route>
 *   /genderswap get <player>
 *   /genderswap menu <player>
 */
public final class GenderSwapCommands {
	private GenderSwapCommands() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("genderswap")
				// ---- player commands ----
				.then(CommandManager.literal("choose")
						.then(CommandManager.literal("boy").executes(context -> choose(context, "boy")))
						.then(CommandManager.literal("girl").executes(context -> choose(context, "girl")))
						.then(CommandManager.literal("random").executes(context -> choose(context, "random"))))
				.then(CommandManager.literal("progress")
						.executes(context -> {
							ChallengeManager.sendProgressSummary(context.getSource().getPlayerOrThrow());
							return 1;
						}))
				.then(CommandManager.literal("done")
						.then(CommandManager.argument("task", StringArgumentType.word())
								.executes(context -> {
									ChallengeManager.markBuildDone(context.getSource().getPlayerOrThrow(),
											StringArgumentType.getString(context, "task"));
									return 1;
								})))
				// ---- admin commands ----
				.then(CommandManager.literal("reset")
						.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
						.then(CommandManager.argument("player", EntityArgumentType.player())
								.executes(context -> {
									ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
									PlayerDataManager.get(target).resetAll();
									PlayerDataManager.markDirty();
									context.getSource().sendFeedback(() -> Text.literal(
											"Reset " + target.getName().getString() + ". They will see the menu again."), true);
									ChallengeManager.sendStartMenu(target);
									return 1;
								})))
				.then(CommandManager.literal("set")
						.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
						.then(CommandManager.argument("player", EntityArgumentType.player())
								.then(CommandManager.literal("boy_route").executes(context -> setRoute(context, Route.BOY_ROUTE)))
								.then(CommandManager.literal("girl_route").executes(context -> setRoute(context, Route.GIRL_ROUTE)))))
				.then(CommandManager.literal("get")
						.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
						.then(CommandManager.argument("player", EntityArgumentType.player())
								.executes(context -> {
									ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
									PlayerData data = PlayerDataManager.get(target);
									String route = data.hasChosen() ? data.getRoute().getId() : "not chosen yet";
									context.getSource().sendFeedback(() -> Text.literal(
											target.getName().getString() + ": route=" + route
													+ ", phase=" + (data.getPhase() + 1)), false);
									return 1;
								})))
				.then(CommandManager.literal("menu")
						.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
						.then(CommandManager.argument("player", EntityArgumentType.player())
								.executes(context -> {
									ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
									PlayerData data = PlayerDataManager.get(target);
									if (data.hasChosen()) {
										context.getSource().sendFeedback(() -> Text.literal(
												target.getName().getString()
														+ " already chose. Use /genderswap reset first.")
												.formatted(Formatting.YELLOW), false);
									} else {
										ChallengeManager.sendStartMenu(target);
										context.getSource().sendFeedback(() -> Text.literal(
												"Sent the start menu to " + target.getName().getString() + "."), true);
									}
									return 1;
								}))));
	}

	private static int choose(CommandContext<ServerCommandSource> context, String choice) throws CommandSyntaxException {
		ChallengeManager.choose(context.getSource().getPlayerOrThrow(), choice);
		return 1;
	}

	private static int setRoute(CommandContext<ServerCommandSource> context, Route route) throws CommandSyntaxException {
		ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
		PlayerData data = PlayerDataManager.get(target);
		data.resetProgress();
		data.setRoute(route);
		PlayerDataManager.markDirty();
		context.getSource().sendFeedback(() -> Text.literal(
				"Set " + target.getName().getString() + " to " + route.getId() + "."), true);
		target.sendMessage(Text.literal("An admin set your route to " + route.getDisplayName() + " route.")
				.formatted(Formatting.YELLOW), false);
		ChallengeManager.sendProgressSummary(target);
		return 1;
	}
}
