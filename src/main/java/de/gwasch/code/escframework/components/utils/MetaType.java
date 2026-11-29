package de.gwasch.code.escframework.components.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import de.gwasch.code.escframework.components.annotations.Base;
import de.gwasch.code.escframework.components.annotations.Client;
import de.gwasch.code.escframework.components.annotations.Core;
import de.gwasch.code.escframework.components.annotations.Thiz;
import de.gwasch.code.escframework.utils.gapsort.GapComparable;

/**
 * Defines a meta type for components
 */
public class MetaType implements GapComparable<MetaType> {

	// todo, Class<?> instanzen aufbereiten, um multi-polymorphie zu unterstützen
	private Class<?> interfaceType;
	private Class<?> implementationType;

	private boolean instantiable;

	private Field thizField;

	private Class<?> baseType; // todo, redundant, weil entspricht base.getInterfaceType()?
	private Field baseField;

	private Class<?> coreType;
	private Field coreField;

	private Class<?> clientType;
	private boolean allowNullClient;
	private Field clientField;

	private List<Field> expFields;

	private List<Method> guardedMethods;
	private List<AsteriskMethod> asteriskMethods;

	private Class<?> afterType;
	private Class<?> beforeType;

	private MetaType base;
	private List<MetaType> extensions;

	/**
	 * Constructs a {@code MetaType}.
	 */
	public MetaType() {

		interfaceType = null;
		implementationType = null;

		instantiable = false;

		base = null;
		extensions = new ArrayList<>();

		thizField = null;

		baseType = null;
		baseField = null;

		coreType = null;
		coreField = null;

		clientType = null;
		allowNullClient = false;
		clientField = null;

		expFields = new ArrayList<>();

		guardedMethods = new ArrayList<>();
		asteriskMethods = new ArrayList<>();

		afterType = null;
		beforeType = null;
	}

	/**
	 * Returns the interface type.
	 * 
	 * @return the interface type
	 */
	public Class<?> getInterfaceType() {
		return interfaceType;
	}

	/**
	 * Sets the interface type
	 * 
	 * @param interfacetype the interface type
	 */
	public void setInterfaceType(Class<?> interfacetype) {
		interfaceType = interfacetype;
	}

	/**
	 * Returns the class which implements the component
	 * 
	 * @return the component class
	 */
	public Class<?> getImplementationType() {
		return implementationType;
	}

	/**
	 * Sets the class which implements the component.
	 * 
	 * @param impltype the component class
	 */
	public void setImplementationType(Class<?> impltype) {
		implementationType = impltype;
	}

	/**
	 * Returns if the component is instantiable
	 * 
	 * @return if the component is instantiable
	 */
	public boolean isInstantiable() {
		return instantiable;
	}

	/**
	 * Sets if the component is instantiable
	 * 
	 * @param instantiable if instantiable
	 */
	public void setInstantiable(boolean instantiable) {
		this.instantiable = instantiable;
	}

	/**
	 * Returns the {@code Thiz} field.
	 * 
	 * @see Thiz
	 * @return the {@code Thiz} field
	 */
	public Field getThizField() {
		return thizField;
	}

	/**
	 * Sets the {@code Thiz} field
	 * 
	 * @see Thiz
	 * @param thiz the {@code Thiz} field
	 */
	public void setThizField(Field thiz) {
		thizField = thiz;
	}

	/**
	 * Returns the base interface type.
	 * 
	 * @return the base interface type
	 */
	public Class<?> getBaseType() {
		return baseType;
	}

	/**
	 * Returns if the component has a base component, i.e. if a base type is set.
	 * 
	 * @return if the component has a base component
	 */
	public boolean hasBase() {
		return baseType != null;
	}

	/**
	 * Sets the base interface type
	 * 
	 * @param basetype the base interface type
	 */
	public void setBaseType(Class<?> basetype) {
		if (basetype == null || basetype.equals(void.class))
			return;
		baseType = basetype;
	}

	/**
	 * Returns the {@code Base} field.
	 * 
	 * @see Base
	 * @return the {@code Base} field
	 */
	public Field getBaseField() {
		return baseField;
	}

	/**
	 * Sets the {@code Base} field.
	 * 
	 * @see Base
	 * @param base the {@code Base} field
	 */
	public void setBaseField(Field base) {
		baseField = base;
	}

	/**
	 * Returns the core interface type.
	 * 
	 * @return the core interface type
	 */
	public Class<?> getCoreType() {
		return coreType;
	}

	/**
	 * Returns if the component is an extension, i.e. if a core type is set.
	 * 
	 * @return if the component has a base component
	 */
	public boolean isExtension() {
		return coreType != null;
	}

	/**
	 * Sets the core interface type of an extension.
	 * 
	 * @param coretype the interface type
	 */
	public void setCoreType(Class<?> coretype) {
		if (coretype == null || coretype.equals(void.class))
			return;
		coreType = coretype;
	}

	/**
	 * Returns the {@code Core} field.
	 * 
	 * @see Core
	 * @return the {@code Core} field
	 */
	public Field getCoreField() {
		return coreField;
	}

	/**
	 * Sets the {@code Core} field.
	 * 
	 * @see Core
	 * @param core the {@code Core} field
	 */
	public void setCoreField(Field core) {
		coreField = core;
	}

	/**
	 * Returns the client interface type.
	 * 
	 * @return the client interface type
	 */
	public Class<?> getClientType() {
		return clientType;
	}

	/**
	 * Returns if the extension has a client.
	 * 
	 * @return if the extension has a client
	 */
	public boolean hasClient() {
		return clientType != null;
	}

	/**
	 * Sets the client interface type of an extension.
	 * 
	 * @param clienttype the interface type
	 */
	public void setClientType(Class<?> clienttype) {
		if (clienttype == null || clienttype.equals(void.class))
			return;
		clientType = clienttype;
	}

	/**
	 * Checks if null clients are allowed.
	 * 
	 * @return if null clients are allowed
	 */
	public boolean allowNullClient() {
		return allowNullClient;
	}

	/**
	 * Defines if null clients are allowed for extension with a client.
	 * 
	 * @param allowNullClient if null clients are allowed
	 */
	public void setAllowNullClient(boolean allowNullClient) {
		this.allowNullClient = allowNullClient;
	}

	/**
	 * Returns the {@code Client} field.
	 * 
	 * @see Client
	 * @return the {@code Client} field
	 */
	public Field getClientField() {
		return clientField;
	}

	/**
	 * Sets the {@code Client} field.
	 * 
	 * @see Client
	 * @param client the {@code Client} field
	 */
	public void setClientField(Field client) {
		clientField = client;
	}

	/**
	 * Adds an expansion field.
	 * 
	 * @param expansion the expansion field
	 */
	public void addExpField(Field expansion) {
		expFields.add(expansion);
	}

	/**
	 * Returns all expansion fields.
	 * 
	 * @return all expansion fields
	 */
	public List<Field> getExpFields() {
		return expFields;
	}

	/**
	 * Returns if the component has expansions.
	 * 
	 * @return if the component has expansions
	 */
	public boolean hasExpansions() {
		return expFields.size() > 0;
	}

	/**
	 * Adds a guarded method.
	 * 
	 * @param guardedMethod the method
	 */
	public void addGuardedMethod(Method guardedMethod) {
		guardedMethods.add(guardedMethod);
	}

	/**
	 * Returns all guarded methods of the component which includes guarded methods
	 * of the component itself and all guarded methods of the base component and all
	 * guarded methods of all extensions.
	 * 
	 * @return all guarded methods
	 */
	public List<Method> getAllGuardedMethods() {

		List<Method> guardedMethods = new LinkedList<>();
		guardedMethods.addAll(this.guardedMethods);

		if (base != null) {
			guardedMethods.addAll(base.getAllGuardedMethods());
		}

		for (MetaType extension : extensions) {
			guardedMethods.addAll(extension.getAllGuardedMethods());
		}

		// NOTE: expansions are not considered because they do not belong to "this"
		// Object todo

		return guardedMethods;
	}

	/**
	 * Returns guarded methods of the component.
	 * 
	 * @return guarded methods of the component
	 */
	public List<Method> getGuardedMethods() {
		return guardedMethods;
	}

	/**
	 * Adds an asterisk method.
	 * 
	 * @see AsteriskType
	 * @param asteriskMethod an asterisk method
	 */
	public void addAsteriskMethod(AsteriskMethod asteriskMethod) {
		asteriskMethods.add(asteriskMethod);
	}

	/**
	 * Returns the asterisk methods.
	 * 
	 * @return the asterisk methods
	 */
	public List<AsteriskMethod> getAsteriskMethods() {
		return asteriskMethods;
	}

	/**
	 * Returns the {@code after} interface type.
	 * 
	 * @return the {@code after} interface type
	 */
	public Class<?> getAfterType() {
		return afterType;
	}

	/**
	 * Sets the {@code after} interface type of an extension.
	 * 
	 * @param aftertype the {@code after} type
	 */
	public void setAfterType(Class<?> aftertype) {
		if (aftertype == null || aftertype.equals(void.class))
			return;
		afterType = aftertype;
	}

	/**
	 * Returns the {@code before} interface type.
	 * 
	 * @return the {@code before} interface type
	 */
	public Class<?> getBeforeType() {
		return beforeType;
	}

	/**
	 * Sets the {@code before} interface type of an extension.
	 * 
	 * @param beforetype the {@code before} type
	 */
	public void setBeforeType(Class<?> beforetype) {
		if (beforetype == null || beforetype.equals(void.class))
			return;
		beforeType = beforetype;
	}

	/**
	 * Returns the base meta type.
	 * 
	 * @return the base meta type
	 */
	public MetaType getBase() {
		return base;
	}

	/**
	 * Sets the base meta type.
	 * 
	 * @param base the base meta type
	 */
	public void setBase(MetaType base) {
		this.base = base;
	}

	/**
	 * Adds an extension meta type.
	 * 
	 * @param extension an extension meta type
	 */
	public void addExtension(MetaType extension) {
		extensions.add(extension);
	}

	/**
	 * Returns meta types of the extensions.
	 * 
	 * @return meta type of the extensions
	 */
	public List<MetaType> getExtensions() {
		return extensions;
	}

	/**
	 * Checks if a method is covered by the base component
	 * 
	 * @param metaMethod the correpsonding meta method
	 * @param args       the arguments
	 * @return if the method is covered by the base component
	 */
	public boolean isInheriting(MetaMethod metaMethod, Object[] args) {

		if (hasBase()) {
			return base.hasMethod(metaMethod, args);
		} else {
			return false;
		}
	}

	private boolean hasMethod(MetaMethod metaMethod, Object[] args) {

		Method method = metaMethod.getDeclaredMethod(interfaceType, args);

		if (method != null) {
			return true;
		}

		for (MetaType extension : extensions) {
			if (extension.hasMethod(metaMethod, args)) {
				return true;
			}
		}

		if (hasBase()) {
			if (base.hasMethod(metaMethod, args)) {
				return true;
			}
		}

		return false;
	}

//	public boolean isInheriting(MetaType base) {
//		if (this.base == null)
//			return false;
//		if (this.base.equals(base))
//			return true;
//		return this.base.isInheriting(base);
//	}

//	public boolean isInheritingExtension(MetaType base) {
//
//		for (MetaType extension : extensions) {
//
//			if (extension.isInheriting(base)) {
//				return true;
//			}
//		}
//
//		return false;
//	}

	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof MetaType cmp)) {
			return false;
		}
		return getInterfaceType().equals(cmp.getInterfaceType());
	}

	public Result compareTo(MetaType cmp) {
		if (afterType != null && afterType.equals(cmp.interfaceType)
				|| cmp.beforeType != null && cmp.beforeType.equals(interfaceType)) {
			// System.out.println(interfaceType.getSimpleName() + " > " +
			// cmp.interfaceType.getSimpleName());
			return Result.Greater;
		}

		if (cmp.afterType != null && cmp.afterType.equals(interfaceType)
				|| beforeType != null && beforeType.equals(cmp.interfaceType)) {
			// System.out.println(interfaceType.getSimpleName() + " < " +
			// cmp.interfaceType.getSimpleName());
			return Result.Lower;
		}

		// System.out.println(interfaceType.getSimpleName() + " == " +
		// cmp.interfaceType.getSimpleName());

		return Result.Unknown;
	}

	public String toString() {
		return interfaceType.getName();
	}
}