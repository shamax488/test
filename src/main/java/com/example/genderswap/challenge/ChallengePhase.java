package com.example.genderswap.challenge;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * A challenge phase: a themed set of tasks plus a reward that is granted
 * when every task in the phase is complete.
 */
public record ChallengePhase(String name, List<ChallengeTask> tasks, Consumer<ServerPlayerEntity> reward) {
}
