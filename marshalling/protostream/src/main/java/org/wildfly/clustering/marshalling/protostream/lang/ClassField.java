/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.marshalling.protostream.lang;

import java.io.IOException;
import java.lang.reflect.Array;

import org.infinispan.protostream.descriptors.WireType;
import org.wildfly.clustering.marshalling.protostream.Field;
import org.wildfly.clustering.marshalling.protostream.FieldMarshaller;
import org.wildfly.clustering.marshalling.protostream.ProtoStreamReader;
import org.wildfly.clustering.marshalling.protostream.ProtoStreamWriter;
import org.wildfly.clustering.marshalling.protostream.ScalarClass;
import org.wildfly.clustering.marshalling.protostream.ScalarMarshaller;

/**
 * Various strategies for marshalling a Class.
 * @author Paul Ferraro
 */
enum ClassField implements Field<Class<?>> {
	ANY(ScalarClass.ANY),
	ID(ScalarClass.ID),
	NAME(ScalarClass.NAME),
	FIELD(ScalarClass.FIELD),
	ARRAY(new FieldMarshaller<>() {
		@Override
		public Class<?> readFrom(ProtoStreamReader reader) throws IOException {
			int dimensions = reader.readUInt32();
			Class<?> componentClass = Object.class;
			while (!reader.isAtEnd()) {
				int tag = reader.readTag();
				int index = WireType.getTagFieldNumber(tag);
				if (index == ANY.getIndex()) {
					componentClass = ScalarClass.ANY.readFrom(reader);
				} else {
					reader.skipField(tag);
				}
			}
			for (int i = 0; i < dimensions; ++i) {
				componentClass = Array.newInstance(componentClass, 0).getClass();
			}
			return componentClass;
		}

		@Override
		public void writeTo(ProtoStreamWriter writer, Class<?> targetClass) throws IOException {
			int dimensions = 0;
			Class<?> componentClass = targetClass;
			while (componentClass.isArray() && !componentClass.getComponentType().isPrimitive()) {
				componentClass = componentClass.getComponentType();
				dimensions += 1;
			}
			writer.writeVarint32(dimensions);
			if (componentClass != Object.class) {
				writer.writeTag(ANY);
				ScalarClass.ANY.writeTo(writer, componentClass);
			}
		}

		@Override
		public Class<? extends Class<?>> getJavaClass() {
			return ScalarClass.ANY.getJavaClass();
		}

		@Override
		public WireType getWireType() {
			return WireType.VARINT;
		}
	}),
	;
	private static final ClassField[] FIELDS = values();
	@SuppressWarnings("Immutable")
	private final FieldMarshaller<Class<?>> marshaller;

	ClassField(ScalarMarshaller<Class<?>> marshaller) {
		this(marshaller.toFieldMarshaller());
	}

	ClassField(FieldMarshaller<Class<?>> marshaller) {
		this.marshaller = marshaller;
	}

	@SuppressWarnings("EnumOrdinal")
	@Override
	public int getIndex() {
		return this.ordinal() + 1;
	}

	@Override
	public FieldMarshaller<Class<?>> getMarshaller() {
		return this.marshaller;
	}

	static ClassField fromIndex(int index) {
		return (index > 0) && (index <= FIELDS.length) ? FIELDS[index - 1] : null;
	}
}
