package com.recruitment.util.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class AccentHelperTest {

	@Test
	void unaccent_removesVietnameseDiacriticsAndLowercases() {
		assertEquals("ha noi", AccentHelper.unaccent("Hà Nội"));
		assertEquals("lap trinh vien", AccentHelper.unaccent("Lập Trình Viên"));
	}

	@Test
	void normalizeForSearch_trimsAndReturnsNullWhenBlank() {
		assertEquals("backend java", AccentHelper.normalizeForSearch("  Backend Java  "));
		assertNull(AccentHelper.normalizeForSearch("   "));
		assertNull(AccentHelper.normalizeForSearch(null));
	}

	@Test
	void escapeLike_escapesWildcards() {
		assertEquals("100\\%", AccentHelper.escapeLike("100%"));
		assertEquals("a\\_b", AccentHelper.escapeLike("a_b"));
		assertNull(AccentHelper.escapeLike(null));
	}
}
