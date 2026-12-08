/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.clustering.context;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Default {@link Contextualizer} factory that applies a number of contexts.
 * @author Paul Ferraro
 */
public enum DefaultContextualizerFactory implements ContextualizerFactory {
	/** The default extensible contextualizer factory */
	INSTANCE;

	@SuppressWarnings("Immutable")
	private final List<ContextualizerFactory> factories;

	DefaultContextualizerFactory() {
		ContextualizerFactory defaultContextualizerFactory = new ContextualizerFactory() {
			@Override
			public Contextualizer createContextualizer(ClassLoader loader) {
				return Contextualizer.withContextProvider(ThreadContextClassLoaderReference.CURRENT.provide(loader));
			}
		};
		this.factories = Stream.concat(Stream.of(defaultContextualizerFactory), ServiceLoader.load(ContextualizerFactory.class, ContextualizerFactory.class.getClassLoader()).stream().map(ServiceLoader.Provider::get)).collect(Collectors.toUnmodifiableList());
	}

	@Override
	public Contextualizer createContextualizer(ClassLoader loader) {
		List<Contextualizer> contextualizers = new ArrayList<>(this.factories.size());
		for (ContextualizerFactory factory : this.factories) {
			contextualizers.add(factory.createContextualizer(loader));
		}
		return Contextualizer.composite(contextualizers);
	}
}
