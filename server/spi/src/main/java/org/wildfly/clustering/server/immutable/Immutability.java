/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.server.immutable;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Tests for immutability.
 * @author Paul Ferraro
 */
public interface Immutability extends Predicate<Object> {

	@Override
	default Immutability and(Predicate<? super Object> immutability) {
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				return Immutability.this.test(object) && immutability.test(object);
			}
		};
	}

	@Override
	default Immutability negate() {
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				return !Immutability.this.test(object);
			}
		};
	}

	@Override
	default Immutability or(Predicate<? super Object> immutability) {
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				return Immutability.this.test(object) || immutability.test(object);
			}
		};
	}

	/**
	 * Returns an immutability predicate using the default set of predicates.
	 * @return an immutability predicate using the default set of predicates.
	 */
	static Immutability getDefault() {
		return compose(List.of());
	}

	/**
	 * Returns a immutability predicate composed of the default set followed by the the specified predicates.
	 * @param immutabilities zero or more immutability predicates
	 * @return a immutability predicate composed of the default set followed by the the specified predicates.
	 */
	static Immutability compose(Iterable<? extends Immutability> immutabilities) {
		return new Immutability() {
			private final Immutability unmodifiable = new UnmodifiableImmutability(this);

			@Override
			public boolean test(Object object) {
				for (Iterable<? extends Immutability> immutabilitySet : List.of(EnumSet.allOf(DefaultImmutability.class), immutabilities)) {
					for (Immutability immutability : immutabilitySet) {
						if (immutability.test(object)) {
							return true;
						}
					}
				}
				return this.unmodifiable.test(object);
			}
		};
	}

	/**
	 * Returns an immutability predicate using the specified collection of concrete immutable classes.
	 * @param immutableClasses a collection of immutable classes
	 * @return an immutability predicate using the specified collection of concrete immutable classes.
	 */
	static Immutability classes(Collection<Class<?>> immutableClasses) {
		Set<Class<?>> classes = UnmodifiableImmutability.identitySet(immutableClasses);
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				return (object == null) || classes.contains(object.getClass());
			}
		};
	}

	/**
	 * Returns an immutability predicate using the specified collection of immutable objects.
	 * @param immutableObjects a collection of immutable objects.
	 * @return an immutability predicate using the specified collection of immutable objects.
	 */
	static Immutability identity(Collection<Object> immutableObjects) {
		Set<Object> objects = UnmodifiableImmutability.identitySet(immutableObjects);
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				return (object == null) || objects.contains(object);
			}
		};
	}

	/**
	 * Returns an immutability predicate using the specified collection of potentially non-concrete classes.
	 * @param immutableClasses a collection of potentially non-concrete immutable classes
	 * @return an immutability predicate using the specified collection of potentially non-concrete classes.
	 */
	static Immutability instanceOf(Collection<Class<?>> immutableClasses) {
		return new Immutability() {
			@Override
			public boolean test(Object object) {
				if (object == null) return true;
				for (Class<?> immutableClass : immutableClasses) {
					if (immutableClass.isInstance(object)) return true;
				}
				return false;
			}
		};
	}
}
