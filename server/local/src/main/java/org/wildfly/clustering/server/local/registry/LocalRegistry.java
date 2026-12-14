/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.server.local.registry;

import java.util.AbstractMap;
import java.util.Map;

import org.wildfly.clustering.function.Runner;
import org.wildfly.clustering.server.local.LocalGroup;
import org.wildfly.clustering.server.local.LocalGroupMember;
import org.wildfly.clustering.server.registry.Registry;

/**
 * Local {@link Registry}.
 * @param <K> the registry key type
 * @param <V> the registry value type
 * @author Paul Ferraro
 */
public interface LocalRegistry<K, V> extends Registry<LocalGroupMember, K, V> {

	@Override
	LocalGroup getGroup();

	/**
	 * Returns a local registry for the specified group and entry composed of the local member name and specified value.
	 * @param group the local group
	 * @param value the local registry value
	 * @return a local registry for the specified group and entry composed of the local member name and specified value.
	 * @param <V> the registry value type
	 */
	static <V> LocalRegistry<String, V> ofLocalMemberName(LocalGroup group, V value) {
		return of(group, new AbstractMap.SimpleImmutableEntry<>(group.getLocalMember().getName(), value));
	}

	/**
	 * Returns a local registry for the specified group and entry.
	 * @param group the local group
	 * @param entry the local registry entry
	 * @return a local registry for the specified group and entry.
	 * @param <K> the registry key type
	 * @param <V> the registry value type
	 */
	static <K, V> LocalRegistry<K, V> of(LocalGroup group, Map.Entry<K, V> entry) {
		return new DefaultLocalRegistry<>(group, entry, Runner.of());
	}
}
