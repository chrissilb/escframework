package de.gwasch.code.escframework.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import de.gwasch.code.escframework.node.model.Component;
import de.gwasch.code.escframework.node.model.Dependency;
import de.gwasch.code.escframework.node.registries.GlobalRegistry;
import de.gwasch.code.escframework.node.registries.LocalRegistry;
import de.gwasch.code.escframework.states.states.DependencyType;

class NodeRegistryTest {

	@Test
	void globalRegistryHandlesNullUnqualifiedAndUnknownPrefixesSafely() {
		GlobalRegistry global = GlobalRegistry.getInstance();
		assertSame(global, GlobalRegistry.getInstance());

		assertNull(global.find(null));
		assertNull(global.find("unqualified"));
		assertNull(global.find(".leadingDot"));
		assertNull(global.find("unknownNode.myComponent"));
	}

	@Test
	void localRegistryRegistersAndFindsComponentManager() {
		LocalRegistry local = LocalRegistry.getInstance();
		assertSame(local, LocalRegistry.getInstance());
		assertSame(NodeManager.getInstance(), NodeManager.getInstance());

		Component model = new Component();
		model.setName("testComponent");
		model.setSource("de.gwasch.code.escframework.node.Dummy");
		model.setAutostart(true);

		ComponentManager cm = new ComponentManager(model);
		String key = "unitTestNode.testComponent";
		local.register(key, cm);

		assertSame(cm, local.find(key));
		assertEquals("de.gwasch.code.escframework.node.Dummy", model.getQualifiedSource());
	}

	@Test
	void dependencyModelPreservesQualifiedRefAndTypes() {
		Dependency dep = new Dependency();
		dep.setRef("remoteNode.serviceA");
		dep.setStartType(DependencyType.Active);
		dep.setStopType(DependencyType.Passive);

		assertEquals("remoteNode.serviceA", dep.getQualifiedRef());
		assertEquals(DependencyType.Active, dep.getStartType());
		assertEquals(DependencyType.Passive, dep.getStopType());
	}
}
