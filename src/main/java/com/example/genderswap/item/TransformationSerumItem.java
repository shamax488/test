package com.example.genderswap.item;

import com.example.genderswap.challenge.ChallengeManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Transformation Serum: when used, switches the player to the opposite
 * route (girl_route -> boy_route and vice versa) and resets the current
 * route's challenge progress.
 */
public class TransformationSerumItem extends Item {
	public TransformationSerumItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient() && user instanceof ServerPlayerEntity player) {
			ChallengeManager.switchRoute(player);
			player.sendMessage(Text.literal("The serum takes effect...").formatted(Formatting.LIGHT_PURPLE), true);
			if (!player.getAbilities().creativeMode) {
				stack.decrement(1);
			}
		}
		return ActionResult.SUCCESS;
	}
}
