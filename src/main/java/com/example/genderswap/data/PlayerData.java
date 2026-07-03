package com.example.genderswap.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Per-player persistent data: chosen route, current challenge phase,
 * completed task ids and progress counters for the current phase.
 */
public class PlayerData {
	private String route;
	private int phase;
	private Set<String> completedTasks = new HashSet<>();
	private Map<String, Integer> counters = new HashMap<>();

	public boolean hasChosen() {
		return route != null;
	}

	public Route getRoute() {
		return route == null ? null : Route.fromId(route);
	}

	public void setRoute(Route newRoute) {
		this.route = newRoute == null ? null : newRoute.getId();
	}

	public int getPhase() {
		return phase;
	}

	public void setPhase(int phase) {
		this.phase = phase;
	}

	public Set<String> getCompletedTasks() {
		if (completedTasks == null) {
			completedTasks = new HashSet<>();
		}
		return completedTasks;
	}

	public Map<String, Integer> getCounters() {
		if (counters == null) {
			counters = new HashMap<>();
		}
		return counters;
	}

	public int incrementCounter(String key) {
		int value = getCounters().getOrDefault(key, 0) + 1;
		getCounters().put(key, value);
		return value;
	}

	/** Resets challenge progress but keeps the route. */
	public void resetProgress() {
		phase = 0;
		getCompletedTasks().clear();
		getCounters().clear();
	}

	/** Full reset: the player will see the start menu again. */
	public void resetAll() {
		route = null;
		resetProgress();
	}
}
