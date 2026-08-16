package com.pushpendra.expensemanager.infrastructure.time;
import java.time.Clock; import java.time.Instant;
public final class SystemTimeProvider { private final Clock clock; public SystemTimeProvider(Clock clock) { this.clock = clock; } public Instant now() { return Instant.now(clock); } }
