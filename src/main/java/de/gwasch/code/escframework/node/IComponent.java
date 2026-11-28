package de.gwasch.code.escframework.node;

/**
 * Lifecycle and configuration interface implemented by components managed by a
 * {@link ComponentManager}.
 */
public interface IComponent {

	/**
	 * Sets a configuration parameter on this component.
	 *
	 * @param name  the parameter name
	 * @param value the parameter value
	 */
	default void setParam(String name, Object value) {}

	/**
	 * Injects a resolved dependency component.
	 *
	 * @param name      the qualified dependency name
	 * @param component the dependency component instance
	 */
	default void setDependency(String name, IComponent component) {}

	/**
	 * Initializes the component after parameters have been set.
	 *
	 * @return {@code true} if initialization succeeded
	 */
	default boolean initialize() { return true; }

	/**
	 * Deinitializes the component during shutdown.
	 *
	 * @return {@code true} if deinitialization succeeded
	 */
	default boolean deinitialize() { return true; }

	/**
	 * Activates the component once dependencies are injected.
	 *
	 * @return {@code true} if activation succeeded
	 */
	boolean activate();

	/**
	 * Deactivates the component before deinitialization.
	 *
	 * @return {@code true} if deactivation succeeded
	 */
	default boolean deactivate() { return true; }
}
