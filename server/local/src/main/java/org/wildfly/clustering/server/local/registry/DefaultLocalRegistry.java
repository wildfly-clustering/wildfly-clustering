/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.server.local.registry;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.wildfly.clustering.server.Registration;
import org.wildfly.clustering.server.local.LocalGroup;
import org.wildfly.clustering.server.local.LocalGroupMember;
import org.wildfly.clustering.server.registry.Registry;
import org.wildfly.clustering.server.registry.RegistryListener;

/**
 * A local registry that only ever contains a single entry.
 * @author Paul Ferraro
 * @param <K> the registry key type
 * @param <V> the registry value type
 */
public class DefaultLocalRegistry<K, V> implements LocalRegistry<K, V> {
	private final LocalGroup group;
	private final Map.Entry<K, V> entry;
	private final AtomicBoolean closed = new AtomicBoolean(false);
	private final Runnable closeTask;

	/**
	 * Constructs a local registry with the specified group and registry entry.
	 * @param group the local group
	 * @param entry the local registry entry
	 * @param closeTask a task to run on {@link Registry#close()}.
	 */
	public DefaultLocalRegistry(LocalGroup group, Map.Entry<K, V> entry, Runnable closeTask) {
		this.group = group;
		this.entry = entry;
		this.closeTask = closeTask;
	}

	@Override
	public LocalGroup getGroup() {
		return this.group;
	}

	@Override
	public Registration register(RegistryListener<K, V> object) {
		// A local registry will never emit events
		return Registration.EMPTY;
	}

	@Override
	public Map<K, V> getEntries() {
		return !this.closed.get() ? Map.of(this.entry.getKey(), this.entry.getValue()) : Map.of();
	}

	@Override
	public Map.Entry<K, V> getEntry(LocalGroupMember member) {
		return !this.closed.get() && this.group.getLocalMember().equals(member) ? this.entry : null;
	}

	@Override
	public void close() {
		if (this.closed.compareAndSet(false, true)) {
			this.closeTask.run();
		}
	}
}
