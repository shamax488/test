package com.example.genderswap.data;

public enum Route {
	BOY_ROUTE("boy_route", "Boy"),
	GIRL_ROUTE("girl_route", "Girl");

	private final String id;
	private final String displayName;

	Route(String id, String displayName) {
		this.id = id;
		this.displayName = displayName;
	}

	public String getId() {
		return id;
	}

	public String getDisplayName() {
		return displayName;
	}

	public Route opposite() {
		return this == BOY_ROUTE ? GIRL_ROUTE : BOY_ROUTE;
	}

	public static Route fromId(String id) {
		for (Route route : values()) {
			if (route.id.equalsIgnoreCase(id)) {
				return route;
			}
		}
		return null;
	}
}
