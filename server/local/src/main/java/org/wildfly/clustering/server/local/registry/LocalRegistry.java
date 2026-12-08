/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.server.local.registry;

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
}
