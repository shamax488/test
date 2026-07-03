package com.example.genderswap;

import com.example.genderswap.challenge.ChallengeManager;
import com.example.genderswap.command.GenderSwapCommands;
import com.example.genderswap.data.PlayerDataManager;
import com.example.genderswap.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GenderSwapMod implements ModInitializer {
	public static final String MOD_ID = "gender_swap_challenge";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModItems.register();

		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> GenderSwapCommands.register(dispatcher));

		ServerLifecycleEvents.SERVER_STARTED.register(PlayerDataManager::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerDataManager.save());

		// Show the starting menu the first time a player joins.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			if (!PlayerDataManager.get(player).hasChosen()) {
				ChallengeManager.sendStartMenu(player);
			} else {
				ChallengeManager.sendProgressSummary(player);
			}
		});

		// Track hostile mob and pillager kills for challenges.
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (damageSource.getAttacker() instanceof ServerPlayerEntity player
					&& entity instanceof HostileEntity) {
				ChallengeManager.onHostileKilled(player, entity);
			}
		});

		// Talking to / trading with villagers counts toward villager tasks.
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (!world.isClient() && player instanceof ServerPlayerEntity serverPlayer
					&& entity instanceof VillagerEntity) {
				ChallengeManager.onVillagerInteract(serverPlayer);
			}
			return ActionResult.PASS;
		});

		LOGGER.info("Gender Swap Challenge Start initialized!");
	}
}
