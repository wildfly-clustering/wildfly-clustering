/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.junit;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Builds a URI relative to some other URI.
 * @author Paul Ferraro
 */
public interface RelativeURIBuilder {

	/**
	 * Appends the specified path to the URI created by this builder.
	 * @param path a URI path
	 * @return a reference to this builder
	 */
	default RelativeURIBuilder addPath(String path) {
		return this.addPath(path, Map.of());
	}

	/**
	 * Appends the specified path and path parameters to the URI created by this builder.
	 * @param path a URI path
	 * @param parameters the path parameters for the specified path
	 * @return a reference to this builder
	 */
	RelativeURIBuilder addPath(String path, Map<String, String> parameters);

	/**
	 * Appends the specified query parameter to the URI created by this builder.
	 * @param parameterName a query parameter name
	 * @param parameterValue a query parameter name
	 * @return a reference to this builder
	 */
	RelativeURIBuilder addParameter(String parameterName, String parameterValue);

	/**
	 * Appends the specified query parameters to the URI created by this builder.
	 * @param parameters a map of query parameters
	 * @return a reference to this builder
	 */
	RelativeURIBuilder addParameters(Map<String, String> parameters);

	/**
	 * Specifies the fragment (e.g. anchor) of the URI created by this builder.
	 * @param fragment a URI fragment
	 * @return a reference to this builder
	 */
	RelativeURIBuilder setFragment(String fragment);

	/**
	 * Builds a URI.
	 * @return a URI
	 */
	URI build();

	/**
	 * Returns a URI builder based on the specified URI.
	 * @param base the base URI
	 * @return a URI builder based on the specified URI.
	 */
	@SuppressWarnings("StringSplitter")
	static RelativeURIBuilder relative(URI base) {
		RelativeURIBuilder builder = URIBuilder.of().setScheme(base.getScheme()).setUserInfo(base.getUserInfo()).setHost(base.getHost()).setPort(base.getPort()).setFragment(base.getFragment());
		if (base.getQuery() != null) {
			for (String pair : base.getRawQuery().split(Pattern.quote("&").toString())) {
				int index = pair.indexOf('=');
				String key = URLDecoder.decode((index >= 0) ? pair.substring(0, index) : pair, StandardCharsets.UTF_8);
				String value = (index >= 0) ? URLDecoder.decode(pair.substring(index + 1), StandardCharsets.UTF_8) : null;
				builder.addParameter(key, value);
			}
		}
		return Optional.of(base.getPath()).filter(Predicate.not(String::isEmpty)).map(builder::addPath).orElse(builder);
	}
}
