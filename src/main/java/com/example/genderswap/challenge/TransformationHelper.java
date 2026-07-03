package com.example.genderswap.challenge;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Shared visual/audio feedback for transformations. */
public final class TransformationHelper {
	private TransformationHelper() {
	}

	public static void playTransformation(ServerPlayerEntity player, String subtitle) {
		player.networkHandler.sendPacket(new TitleS2CPacket(
				Text.literal("Transformation Complete!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD)));
		player.networkHandler.sendPacket(new SubtitleS2CPacket(
				Text.literal(subtitle).formatted(Formatting.AQUA)));

		player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 5 * 20, 0));
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 10 * 20, 0));

		ServerWorld world = (ServerWorld) player.getEntityWorld();
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP,
				SoundCategory.PLAYERS, 1.0f, 1.2f);
		world.spawnParticles(ParticleTypes.END_ROD,
				player.getX(), player.getY() + 1.0, player.getZ(),
				60, 0.6, 1.0, 0.6, 0.05);
		world.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
				player.getX(), player.getY() + 1.0, player.getZ(),
				30, 0.8, 1.0, 0.8, 0.1);
	}
}
