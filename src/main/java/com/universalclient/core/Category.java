package com.universalclient.core;

public enum Category {
	COMBAT("Combat"),
	BASE("Base Finding"),
	VISUAL("Visuals"),
	UTILITY("Utility");

	public final String title;

	Category(String title) {
		this.title = title;
	}
}
