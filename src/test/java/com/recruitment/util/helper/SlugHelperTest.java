package com.recruitment.util.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SlugHelperTest {

	@Test
	void from_buildsSlugFromVietnameseTitle() {
		assertEquals("lap-trinh-java", SlugHelper.from("Lập trình Java"));
	}

	@Test
	void from_returnsItemWhenBlank() {
		assertEquals("item", SlugHelper.from("   "));
		assertEquals("item", SlugHelper.from(null));
	}

	@Test
	void resolve_prefersStoredSlug() {
		assertEquals("custom-slug", SlugHelper.resolve("custom-slug", "Ignored Title"));
		assertEquals("fallback-title", SlugHelper.resolve(null, "Fallback Title"));
	}
}
