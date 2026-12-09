/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.clustering.junit;

import java.net.URI;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit test for {@link URIBuilder}.
 * @author Paul Ferraro
 */
public class URIBuilderTestCase {

	@Test
	public void test() {
		// Minimal
		Assertions.assertThat(URIBuilder.of().build()).hasScheme("http").hasHost("localhost").hasPort(80).hasNoUserInfo().hasPath("").hasNoFragment().hasNoQuery().hasNoParameters().actual();
		// Full
		URI uri = Assertions.assertThat(URIBuilder.of().setScheme("https").setPort(8443).setUserInfo("admin:password").addPath("foo", Map.of("jsessionid", "bar")).addParameter("name1", "value1").addParameter("name2", "value2").setFragment("anchor").build())
				.hasScheme("https").hasPort(8443).hasUserInfo("admin:password").hasPath("/foo;jsessionid=bar").hasParameter("name1", "value1").hasParameter("name2", "value2").hasFragment("anchor")
				.actual();
		// Relative
		Assertions.assertThat(RelativeURIBuilder.relative(uri).addPath("baz", Map.of("version", "qux")).addParameter("multi", "multi1").addParameter("multi", "multi2").build())
				.hasScheme("https").hasPort(8443).hasUserInfo("admin:password").hasPath("/foo;jsessionid=bar/baz;version=qux").hasParameter("name1", "value1").hasParameter("name2", "value2").hasFragment("anchor").hasParameter("multi", "multi1").hasParameter("multi", "multi2");
		// Validate separator normalisation and parameter encoding
		Assertions.assertThat(URIBuilder.of().addPath("/foo/").addPath("/bar/").addParameter("a?b", "c&d").build()).hasScheme("http").hasHost("localhost").hasPort(80).hasPath("/foo/bar").hasParameter("a?b", "c&d").hasNoFragment();
	}
}
