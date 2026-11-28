package de.gwasch.code.escframework.node;

public interface IComponent {

	default void setParam(String name, Object value) {}
	default void setDependency(String name, IComponent component) {}
	default boolean initialize() { return true; }
	default boolean deinitialize() { return true; }
	boolean activate();
	default boolean deactivate() { return true; }
}
