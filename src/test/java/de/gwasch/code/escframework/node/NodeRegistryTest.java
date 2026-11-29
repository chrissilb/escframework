package de.gwasch.code.escframework.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.gwasch.code.escframework.node.model.Component;
import de.gwasch.code.escframework.node.model.Dependency;
import de.gwasch.code.escframework.node.model.Node;
import de.gwasch.code.escframework.node.parsers.NodeParser;
import de.gwasch.code.escframework.node.registries.GlobalRegistry;
import de.gwasch.code.escframework.node.registries.LifecycleRequest;
import de.gwasch.code.escframework.node.registries.LifecycleResponse;
import de.gwasch.code.escframework.node.registries.LocalRegistry;
import de.gwasch.code.escframework.node.registries.RemoteRegistry;
import de.gwasch.code.escframework.states.states.DependencyType;

class NodeRegistryTest {

	public static class SampleNodeComponent implements IComponent {
		private Object paramValue;

		@Override
		public void setParam(String name, Object value) {
			this.paramValue = value;
		}

		@Override
		public boolean activate() {
			return paramValue == null || paramValue != null;
		}
	}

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

	@Test
	void nodeParserParsesXmlWithTypedParamsAndDependencies(@TempDir Path tempDir) throws Exception {
		Path xmlFile = tempDir.resolve("node.xml");
		Files.writeString(xmlFile, """
				<?xml version="1.0" encoding="UTF-8"?>
				<node name="alpha" port="9090" path="de.gwasch.app">
					<registries>
						<registry name="beta" host="127.0.0.1" port="9091" ttl="5000"/>
					</registries>
					<components>
						<component name="CompA" autostart="true">
							<params>
								<param name="count" value="42"/>
								<param name="ratio" value="3.5"/>
								<param name="label" value="ok"/>
							</params>
							<dependencies>
								<dependency ref="beta.CompB" startType="Active" stopType="Passive"/>
							</dependencies>
						</component>
					</components>
				</node>
				""");

		Node parsed = NodeParser.parse(xmlFile.toString());
		assertEquals("alpha", parsed.getName());
		assertEquals(9090, parsed.getPort());
		assertEquals("de.gwasch.app", parsed.getPath());
		assertEquals(1, parsed.getRegistries().size());
		assertEquals("beta", parsed.getRegistries().get(0).getName());
		assertEquals(5000, parsed.getRegistries().get(0).getTtl());

		Component comp = parsed.getComponents().get(0);
		assertEquals(42, comp.getParams().get(0).getValue());
		assertEquals(3.5, comp.getParams().get(1).getValue());
		assertEquals("ok", comp.getParams().get(2).getValue());
		assertEquals(DependencyType.Active, comp.getDependencies().get(0).getStartType());
		assertEquals(DependencyType.Passive, comp.getDependencies().get(0).getStopType());
	}

	@Test
	void remoteServerRegistryAndLifecycleWorkEndToEnd() throws Exception {
		NodeManager.getInstance().reset();
		Component model = new Component();
		model.setName("compA");
		model.setSource(SampleNodeComponent.class.getName());

		ComponentManager localCm = new ComponentManager(model);
		String qualifiedName = "remoteNode.compA";
		LocalRegistry.getInstance().register(qualifiedName, localCm);

		Server server = new Server(0);
		int port = server.getLocalPort();
		server.start();
		Thread mainLoop = new Thread(server::main, "server-main-test");
		mainLoop.start();

		try (RemoteRegistry remote = new RemoteRegistry("localhost", port, 3000)) {
			assertNull(remote.find("remoteNode.missing"));

			IComponentManager found = remote.find(qualifiedName);
			assertNotNull(found);
			assertNotNull(found.getLifecycleState());
			assertNotNull(found.getComponent());
			assertEquals(LifecycleState.Deployed, found.getLifecycleState().getValue());

			assertTrue(found.getComponent().activate());
			assertEquals(LifecycleState.Active, localCm.getLifecycleState().getValue());

			assertTrue(found.getComponent().deactivate());
			assertEquals(LifecycleState.Initialized, localCm.getLifecycleState().getValue());

			LifecycleResponse resp = (LifecycleResponse) remote
					.sendRequest(new LifecycleRequest(qualifiedName, LifecycleState.Deployed));
			assertTrue(resp.isSuccess());
			assertEquals(LifecycleState.Deployed, resp.getCurrentState());
			assertEquals(LifecycleState.Deployed, localCm.getLifecycleState().getValue());
		} finally {
			server.shutdown();
			server.join(2000);
			mainLoop.join(2000);
			NodeManager.getInstance().reset();
		}
	}
}
