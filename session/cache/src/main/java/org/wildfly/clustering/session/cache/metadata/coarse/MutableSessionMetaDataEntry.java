/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.session.cache.metadata.coarse;

import java.time.Duration;
import java.time.Instant;

import org.wildfly.clustering.server.offset.Value;

/**
 * {@link SessionMetaDataEntry} decorator that captures mutations via a {@link MutableSessionMetaDataOffsetValues}.
 * @author Paul Ferraro
 */
public class MutableSessionMetaDataEntry extends AbstractSessionMetaDataEntry {
	private final ImmutableSessionMetaDataEntry entry;
	private final Value<Duration> timeout;
	private final Value<Instant> lastAccessStartTime;
	private final Value<Instant> lastAccessEndTime;

	/**
	 * A mutable session metadata entry using the specified offset values.
	 * @param entry a metadata entry
	 * @param values a set of offset values
	 */
	public MutableSessionMetaDataEntry(ImmutableSessionMetaDataEntry entry, MutableSessionMetaDataOffsetValues values) {
		this.entry = entry;
		this.timeout = values.getMaxIdle();
		this.lastAccessStartTime = values.getLastAccessStartTime();
		this.lastAccessEndTime = values.getLastAccessEndTime();
	}

	@SuppressWarnings("ReferenceEquality")
	@Override
	public boolean isNew() {
		return this.entry.isNew() && this.lastAccessStartTime.get() == this.lastAccessEndTime.get();
	}

	@Override
	public Instant getCreationTime() {
		return this.entry.getCreationTime();
	}

	@Override
	public Duration getMaxIdle() {
		return this.timeout.get();
	}

	@Override
	public void setMaxIdle(Duration timeout) {
		this.timeout.set(timeout);
	}

	@Override
	public Value<Instant> getLastAccessStartTime() {
		return this.lastAccessStartTime;
	}

	@Override
	public Value<Instant> getLastAccessEndTime() {
		return this.lastAccessEndTime;
	}
}
