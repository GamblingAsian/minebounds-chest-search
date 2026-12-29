package io.github.chestsearch.core;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/** What is typed in the search box. An item matches when its name contains every typed word, in any order. */
public final class ItemSearch {
	private final List<String> words;

	public ItemSearch(String typed) {
		String clean = clean(typed);
		words = clean.isEmpty() ? List.of() : List.of(clean.split(" "));
	}

	/** Nothing to look for, so nothing should be dimmed. */
	public boolean isEmpty() {
		return words.isEmpty();
	}

	public boolean matches(String name) {
		String clean = clean(name);
		return !words.isEmpty() && words.stream().allMatch(clean::contains);
	}

	/** Lower case letters and numbers with single spaces. Color codes, icons, accents and apostrophes are left out. */
	static String clean(String text) {
		StringBuilder out = new StringBuilder();

		Normalizer.normalize(text.replaceAll("§.", ""), Normalizer.Form.NFKD).codePoints().forEach(c -> {
			if (Character.isLetterOrDigit(c)) {
				out.appendCodePoint(c);
			} else if ((Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '-') && !out.isEmpty()
					&& out.charAt(out.length() - 1) != ' ') {
				out.append(' ');
			}
		});

		return out.toString().strip().toLowerCase(Locale.ROOT);
	}
}
