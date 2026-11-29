package de.gwasch.code.escframework.node.registries;

import java.io.ObjectInputFilter;

/**
 * Factory for the {@link ObjectInputFilter} applied to node socket streams to
 * restrict deserialization to expected framework message and value types.
 */
public final class NodeSerializationFilter {

	private static final String FILTER_PATTERN =
			"maxdepth=20;maxarray=10000;maxrefs=10000;maxbytes=1048576;"
			+ "de.gwasch.code.escframework.node.**;"
			+ "de.gwasch.code.escframework.components.events.**;"
			+ "de.gwasch.code.escframework.components.utils.*;"
			+ "de.gwasch.code.escframework.events.events.**;"
			+ "java.lang.*;java.util.*;!*";

	private NodeSerializationFilter() {
	}

	/**
	 * Creates a fresh {@link ObjectInputFilter} enforcing node deserialization
	 * allowlists and resource limits.
	 *
	 * @return the configured object input filter
	 */
	public static ObjectInputFilter create() {
		return ObjectInputFilter.Config.createFilter(FILTER_PATTERN);
	}
}
