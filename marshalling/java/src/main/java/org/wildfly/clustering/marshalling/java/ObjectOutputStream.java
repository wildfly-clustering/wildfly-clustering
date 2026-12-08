/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.clustering.marshalling.java;

import java.io.IOException;
import java.io.OutputStream;

import org.wildfly.clustering.marshalling.Serializer;

/**
 * An {@link java.io.ObjectInputStream} that annotates classes using a given {@link Serializer}.
 * @author Paul Ferraro
 */
public class ObjectOutputStream extends java.io.ObjectOutputStream {

	private final Serializer<ClassLoader> serializer;

	/**
	 * Creates an object output stream decorator using the specified class loader serializer
	 * @param output the output input stream
	 * @param serializer a class loader serializer
	 * @throws IOException if the object input stream could not be created
	 */
	public ObjectOutputStream(OutputStream output, Serializer<ClassLoader> serializer) throws IOException {
		super(output);
		this.serializer = serializer;
	}

	@Override
	protected void annotateClass(Class<?> targetClass) throws IOException {
		this.serializer.write(this, targetClass.getClassLoader());
	}

	@Override
	protected void annotateProxyClass(Class<?> proxyClass) throws IOException {
		for (Class<?> interfaceClass : proxyClass.getInterfaces()) {
			this.serializer.write(this, interfaceClass.getClassLoader());
		}
		this.serializer.write(this, proxyClass.getClassLoader());
	}
}
