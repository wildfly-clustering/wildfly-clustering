/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.marshalling.protostream.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.AbstractMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Currency;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

import org.wildfly.clustering.function.Supplier;
import org.wildfly.clustering.marshalling.protostream.AbstractSerializationContextInitializer;
import org.wildfly.clustering.marshalling.protostream.ProtoStreamMarshaller;
import org.wildfly.clustering.marshalling.protostream.Scalar;
import org.wildfly.clustering.marshalling.protostream.SerializationContext;
import org.wildfly.clustering.marshalling.protostream.reflect.DecoratorMarshaller;
import org.wildfly.clustering.marshalling.protostream.reflect.SynchronizedDecoratorMarshaller;

/**
 * Serialization context initializer for the {@link java.util} package.
 * @author Paul Ferraro
 */
@SuppressWarnings("JdkObsolete")
public class JavaUtilSerializationContextInitializer extends AbstractSerializationContextInitializer {
	private static final ProtoStreamMarshaller<Collection<Object>> LINKED_LIST_MARSHALLER = new CollectionMarshaller<>(LinkedList::new);
	private static final ProtoStreamMarshaller<Map<Object, Object>> HASH_MAP_MARSHALLER = new MapMarshaller<>(HashMap::new);
	private static final ProtoStreamMarshaller<Map.Entry<Object, Object>> SIMPLE_MAP_ENTRY_MARSHALLER = new MapEntryMarshaller<>(AbstractMap.SimpleEntry::new);

	/**
	 * Creates a new serialization context initializer.
	 */
	public JavaUtilSerializationContextInitializer() {
		super(Collection.class.getPackage());
	}

	@SuppressWarnings("unchecked")
	@Override
	public void registerMarshallers(SerializationContext context) {
		context.registerMarshaller(new SizedCollectionMarshaller<>(ArrayDeque::new));
		context.registerMarshaller(new SizedCollectionMarshaller<>(ArrayList::new));
		context.registerMarshaller(Scalar.BYTE_ARRAY.cast(byte[].class).toMarshaller(BitSet.class, BitSet::isEmpty, BitSet::toByteArray, BitSet::new, BitSet::valueOf));
		context.registerMarshaller(CalendarMarshaller.INSTANCE);
		context.registerMarshaller(Scalar.STRING.cast(String.class).toMarshaller(Currency.class, Currency::getCurrencyCode, Currency::getInstance));
		context.registerMarshaller(context.getMarshaller(Instant.class).wrap(Date.class, Date::toInstant, Date::from));
		context.registerMarshaller(EnumMapMarshaller.INSTANCE);
		context.registerMarshaller(EnumSetMarshaller.INSTANCE);
		context.registerMarshaller(HASH_MAP_MARSHALLER);
		context.registerMarshaller(new SizedCollectionMarshaller<>(HashSet::new));
		context.registerMarshaller(LinkedHashMapMarshaller.INSTANCE);
		context.registerMarshaller(new SizedCollectionMarshaller<>(LinkedHashSet::new));
		context.registerMarshaller(LINKED_LIST_MARSHALLER);
		context.registerMarshaller(LocaleMarshaller.INSTANCE);
		context.registerMarshaller(PropertiesMarshaller.INSTANCE);
		context.registerMarshaller(Scalar.STRING.cast(String.class).toMarshaller(TimeZone.class, TimeZone::getID, Supplier.of(TimeZone.getTimeZone(ZoneOffset.UTC)), TimeZone::getTimeZone));
		context.registerMarshaller(new SortedMapMarshaller<>(TreeMap::new));
		context.registerMarshaller(new SortedSetMarshaller<>(TreeSet::new));
		context.registerMarshaller(UUIDMarshaller.INSTANCE.asMarshaller());

		context.registerMarshaller(SIMPLE_MAP_ENTRY_MARSHALLER);
		context.registerMarshaller(new MapEntryMarshaller<>(AbstractMap.SimpleImmutableEntry::new));

		// Empty collections
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptyList()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptyMap()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptyNavigableMap()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptyNavigableSet()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptySet()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptySortedMap()));
		context.registerMarshaller(ProtoStreamMarshaller.of(Collections.emptySortedSet()));

		// Singleton collections
		context.registerMarshaller(Scalar.ANY.toMarshaller(Collections.singletonList(null).getClass().asSubclass(List.class), list -> list.get(0), Collections::singletonList));
		context.registerMarshaller(SIMPLE_MAP_ENTRY_MARSHALLER.wrap((Class<Map<Object, Object>>) Collections.singletonMap(null, null).getClass().asSubclass(Map.class), map -> new AbstractMap.SimpleEntry<>(map.entrySet().iterator().next()), entry -> Collections.singletonMap(entry.getKey(), entry.getValue())));
		context.registerMarshaller(Scalar.ANY.toMarshaller(Collections.singleton(null).getClass().asSubclass(Set.class), set -> set.iterator().next(), Collections::singleton));

		// Synchronized collection wrappers
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(Collection.class, Collections::synchronizedCollection, Collections.emptyList()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(List.class, Collections::synchronizedList, new LinkedList<>()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(Map.class, Collections::synchronizedMap, Collections.emptyMap()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(NavigableMap.class, Collections::synchronizedNavigableMap, Collections.emptyNavigableMap()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(NavigableSet.class, Collections::synchronizedNavigableSet, Collections.emptyNavigableSet()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(List.class, Collections::synchronizedList, Collections.emptyList()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(Set.class, Collections::synchronizedSet, Collections.emptySet()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(SortedMap.class, Collections::synchronizedSortedMap, Collections.emptySortedMap()));
		context.registerMarshaller(new SynchronizedDecoratorMarshaller<>(SortedSet.class, Collections::synchronizedSortedSet, Collections.emptySortedSet()));

		// Unmodifiable collection wrappers
		context.registerMarshaller(new DecoratorMarshaller<>(Collection.class, Collections::unmodifiableCollection, Collections.emptyList()));
		context.registerMarshaller(new DecoratorMarshaller<>(List.class, Collections::unmodifiableList, new LinkedList<>()));
		context.registerMarshaller(new DecoratorMarshaller<>(Map.class, Collections::unmodifiableMap, Collections.emptyMap()));
		context.registerMarshaller(new DecoratorMarshaller<>(NavigableMap.class, Collections::unmodifiableNavigableMap, Collections.emptyNavigableMap()));
		context.registerMarshaller(new DecoratorMarshaller<>(NavigableSet.class, Collections::unmodifiableNavigableSet, Collections.emptyNavigableSet()));
		context.registerMarshaller(new DecoratorMarshaller<>(List.class, Collections::unmodifiableList, Collections.emptyList()));
		context.registerMarshaller(new DecoratorMarshaller<>(Set.class, Collections::unmodifiableSet, Collections.emptySet()));
		context.registerMarshaller(new DecoratorMarshaller<>(SortedMap.class, Collections::unmodifiableSortedMap, Collections.emptySortedMap()));
		context.registerMarshaller(new DecoratorMarshaller<>(SortedSet.class, Collections::unmodifiableSortedSet, Collections.emptySortedSet()));

		// Unmodifiable collections
		context.registerMarshaller(unmodifiableCollectionMarshaller(LINKED_LIST_MARSHALLER, List.of(Boolean.TRUE).getClass().asSubclass(List.class), List::of));
		context.registerMarshaller(unmodifiableCollectionMarshaller(LINKED_LIST_MARSHALLER, List.of().getClass().asSubclass(List.class), List::of));
		context.registerMarshaller(unmodifiableMapMarshaller(HASH_MAP_MARSHALLER, Map.of(Boolean.TRUE, Boolean.FALSE).getClass().asSubclass(Map.class), Map::ofEntries));
		context.registerMarshaller(unmodifiableMapMarshaller(HASH_MAP_MARSHALLER, Map.of().getClass().asSubclass(Map.class), Map::ofEntries));
		context.registerMarshaller(unmodifiableCollectionMarshaller(LINKED_LIST_MARSHALLER, Set.of(Boolean.TRUE).getClass().asSubclass(Set.class), Set::of));
		context.registerMarshaller(unmodifiableCollectionMarshaller(LINKED_LIST_MARSHALLER, Set.of().getClass().asSubclass(Set.class), Set::of));
	}

	private static <T extends Collection<Object>> ProtoStreamMarshaller<T> unmodifiableCollectionMarshaller(ProtoStreamMarshaller<Collection<Object>> collectionMarshaller, Class<T> targetClass, Function<Object[], T> factory) {
		return collectionMarshaller.wrap(targetClass, collection -> factory.apply(collection.toArray()));
	}

	private static <T extends Map<Object, Object>> ProtoStreamMarshaller<T> unmodifiableMapMarshaller(ProtoStreamMarshaller<Map<Object, Object>> mapMarshaller, Class<T> targetClass, Function<Map.Entry<?, ?>[], T> factory) {
		@SuppressWarnings("unchecked")
		Map.Entry<Object, Object>[] entries = new Map.Entry[0];
		return mapMarshaller.wrap(targetClass, map -> factory.apply(map.entrySet().toArray(entries)));
	}
}
