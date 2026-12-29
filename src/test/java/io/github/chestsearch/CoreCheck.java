package io.github.chestsearch;

import io.github.chestsearch.core.ItemSearch;
import io.github.chestsearch.core.Versions;

/** Checks of the name search and the version numbers, without starting the game. */
public final class CoreCheck {
	private CoreCheck() { }

	public static void main(String[] args) {
		finds("mystic", "Mystic Ash", true);
		finds("MYSTIC ash", "\uE001 §dMystic Ash §7x16", true);
		finds("ash mys", "Mystic Ash", true);
		finds("mystic bow", "Mystic Ash", false);
		finds("elementalists", "Elementalist’s Bow", true);
		finds("elementalist's", "Elementalist’s Bow", true);
		finds("oldur", "Ol'dur's Extractor", true);
		finds("c-136", "C-136 Blaster", true);
		finds("creme", "Crème", true);
		finds("ore bag", "Tattered Ore Bag", true);
		finds("orebag", "Tattered Ore Bag", false);
		finds("", "Mystic Ash", false);
		check("spaces look for nothing", new ItemSearch("   ").isEmpty());
		check("symbols look for nothing", new ItemSearch("\uE001 '").isEmpty());
		check("1.10.0 is newer than 1.9.2", Versions.isNewer("1.10.0", "1.9.2"));
		check("1.0.0 is not newer than itself", !Versions.isNewer("1.0.0", "1.0.0"));
	}

	private static void finds(String typed, String name, boolean expected) {
		check("\"" + typed + "\" in \"" + name + "\" is " + expected, new ItemSearch(typed).matches(name) == expected);
	}

	private static void check(String what, boolean ok) {
		if (!ok) {
			throw new AssertionError(what);
		}

		System.out.println("[test] " + what + " OK");
	}
}
