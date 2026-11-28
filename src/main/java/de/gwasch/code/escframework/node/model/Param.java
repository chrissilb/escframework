package de.gwasch.code.escframework.node.model;

/**
 * Configuration parameter name-value pair for a {@link Component}.
 */
public class Param {

	private String name;
	private Object value;
	
	/**
	 * Constructs an empty {@code Param}.
	 */
	public Param() {
		name = null;
		value = null;
	}
	
	/**
	 * Returns the parameter name.
	 *
	 * @return the parameter name
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Sets the parameter name.
	 *
	 * @param name the parameter name
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * Returns the parameter value.
	 *
	 * @return the parameter value
	 */
	public Object getValue() {
		return value;
	}
	
	/**
	 * Sets the parameter value.
	 *
	 * @param value the parameter value
	 */
	public void setValue(Object value) {
		this.value = value;
	}
}
