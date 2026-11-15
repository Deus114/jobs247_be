package com.recruitment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

@ExtendWith(MockitoExtension.class)
class ApiRateLimitServiceTest {

	@Mock
	private StringRedisTemplate redisTemplate;

	private ApiRateLimitService service;

	@BeforeEach
	void setUp() {
		service = new ApiRateLimitService(
				redisTemplate,
				true,
				2,
				60,
				60,
				60,
				300,
				60);
	}

	@Test
	void consumeAuth_allowsWhenUnderLimit() {
		stubExecuteResult("1:60");

		RateLimitDecision decision = service.consumeAuth("1.2.3.4");

		assertEquals(RateLimitDecision.Outcome.ALLOWED, decision.outcome());
	}

	@Test
	void consumeAuth_limitsWhenOverLimit() {
		stubExecuteResult("3:45");

		RateLimitDecision decision = service.consumeAuth("1.2.3.4");

		assertEquals(RateLimitDecision.Outcome.LIMITED, decision.outcome());
		assertEquals(45, decision.retryAfterSeconds());
	}

	@Test
	void consumeAuth_failClosedWhenRedisThrows() {
		stubExecuteThrows();

		RateLimitDecision decision = service.consumeAuth("1.2.3.4");

		assertEquals(RateLimitDecision.Outcome.UNAVAILABLE, decision.outcome());
	}

	@Test
	void consumeWrite_failOpenWhenRedisThrows() {
		stubExecuteThrows();

		RateLimitDecision decision = service.consumeWrite("user:1");

		assertEquals(RateLimitDecision.Outcome.ALLOWED, decision.outcome());
	}

	@Test
	void disabled_alwaysAllows() {
		ApiRateLimitService disabled = new ApiRateLimitService(
				redisTemplate,
				false,
				1,
				60,
				1,
				60,
				1,
				60);

		assertEquals(RateLimitDecision.Outcome.ALLOWED, disabled.consumeAuth("1.1.1.1").outcome());
	}

	private void stubExecuteResult(String raw) {
		when(redisTemplate.execute(
				ArgumentMatchers.<RedisScript<String>>any(),
				ArgumentMatchers.<String>anyList(),
				any()))
				.thenReturn(raw);
	}

	private void stubExecuteThrows() {
		when(redisTemplate.execute(
				ArgumentMatchers.<RedisScript<String>>any(),
				ArgumentMatchers.<String>anyList(),
				any()))
				.thenThrow(new RuntimeException("redis down"));
	}
}
