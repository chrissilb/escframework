package de.gwasch.code.escframework.node;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.node.model.Component;
import de.gwasch.code.escframework.node.model.Dependency;
import de.gwasch.code.escframework.node.model.Param;
import de.gwasch.code.escframework.node.registries.GlobalRegistry;
import de.gwasch.code.escframework.node.registries.LocalRegistry;
import de.gwasch.code.escframework.states.events.TransitionEvent;
import de.gwasch.code.escframework.states.listeners.ActivityHandler;
import de.gwasch.code.escframework.states.states.ISState;
import de.gwasch.code.escframework.states.states.SimpleState;
import de.gwasch.code.escframework.states.states.SwitchedState;
import de.gwasch.code.escframework.states.transitionmodes.SequentialTransitionMode;

/**
 * Manages the lifecycle, error state, parameters, and dependencies of a local
 * {@link IComponent} instance described by a {@link Component} model.
 */
public class ComponentManager implements IComponentManager {

	private static final Logger LOG = LoggerFactory.getLogger(ComponentManager.class);

	// todo, TransitionListener und TransitionHandler generieren mit Methoden für
	// die verschiedenen Transitionen
	// private void Create() { /* Komponente instanziieren... */ }
	// private void Initialize() { /* Komponente initialisieren... */ }
	// private void Activate() { /* Komponente aktivieren... */ }
	//
	// private void Deactivate() { /* Komponente deaktivieren... */}
	// private void Uninitialize() { /* Komponente deinitialisieren... */ }
	class LifecycleEventHandler extends EventAdapter<TransitionEvent<LifecycleState>> {

		public boolean onProcess(TransitionEvent<LifecycleState> event) {
			LOG.info("{} transitions from {} to {}", model.getName(), event.getOldValue(), event.getNewValue());

//			if (event.getNewValue() == LifecycleState.Initialized) {
//				errorState.setValue(ErrorState.Failed);
//			}

			return true;
		}
	}

	class LifecycleActivityHandler implements ActivityHandler<LifecycleState> {

		public boolean activity(LifecycleState targetValue, LifecycleState currentValue) {

			if (targetValue.ordinal() > currentValue.ordinal()) {
				switch (targetValue) {
				case Deployed:
					break;
				case Created:
					create();
					break;
				case Initialized:
					initialize();
					break;
				case Active:
					activate();
					break;
				}
			} else {
				switch (targetValue) {
				case Deployed:
					break;
				case Created:
					deinitialize();
					break;
				case Initialized:
					deactivate();
					break;
				case Active:
					break;
				}
			}

			if ((targetValue.ordinal() > currentValue.ordinal()) && (errorState.getValue() == ErrorState.Failed)) {
				return false;
			} else {
				return true;
			}
		}

	}

	class ErrorEventHandler extends EventAdapter<TransitionEvent<ErrorState>> {

		public void onFinish(TransitionEvent<ErrorState> event, boolean success) {

		}
	}

	class AvailabilityEventHandler extends EventAdapter<TransitionEvent<Double>> {

		public void onFinish(TransitionEvent<Double> event, boolean success) {

		}
	}

	private ISState<LifecycleState> lifecycleState;
	private SimpleState<ErrorState> errorState;
	private SwitchedState<Double> availabilityIndicator;


	private Component model;
	private IComponent component; // die Komponenten-Instanz...

	/**
	 * Constructs a {@code ComponentManager} for the given component model and
	 * initializes its lifecycle and error states.
	 *
	 * @param componentModel the component configuration model
	 */
	public ComponentManager(Component componentModel) {

		this.model = componentModel;

		lifecycleState = new ISState<LifecycleState>(LifecycleState.class, model.getName() + ".lfs");
		lifecycleState.setTransitionMode(new SequentialTransitionMode<LifecycleState>());
		lifecycleState.setValue(LifecycleState.Deployed);
		lifecycleState.registerTransitionListener(new LifecycleEventHandler());
		lifecycleState.setActivityHandler(new LifecycleActivityHandler());

        errorState = new SimpleState<ErrorState>(ErrorState.class, model.getName() + ".es");
        errorState.setValue(ErrorState.NoError);
        errorState.registerTransitionListener(new ErrorEventHandler());

//        availabilityIndicator = new SwitchedState<Double>(Double.class, componentName + ".avi");
//        availabilityIndicator.getPrimaryState().setValue(0.0);
//        availabilityIndicator.getSecondaryState().setValue(1.0);
//        availabilityIndicator.setPrimaryStateSet(true);
//        availabilityIndicator.registerTransitionListener(new AvailabilityEventHandler());
	}
	
	/**
	 * Returns the integrated strived lifecycle state of the managed component.
	 *
	 * @return the lifecycle state
	 */
	public ISState<LifecycleState> getLifecycleState() {
		return lifecycleState;
	}

	/**
	 * Returns the error state of the managed component.
	 *
	 * @return the error state
	 */
	public SimpleState<ErrorState> getErrorState() {
		return errorState;
	}

	/**
	 * Returns the availability indicator state of the managed component.
	 *
	 * @return the availability indicator state
	 */
	public SwitchedState<Double> getAvailabilityIndicator() {
		return availabilityIndicator;
	}

	/**
	 * Returns the component configuration model.
	 *
	 * @return the component model
	 */
	public Component getModel() {
		return model;
	}
	
	/**
	 * Returns the managed component instance, or {@code null} if not yet created.
	 *
	 * @return the component instance
	 */
	public IComponent getComponent() {
		return component;
	}

	/**
	 * Resolves all declared dependencies of the component model against the
	 * {@link GlobalRegistry}.
	 */
	public void resolveDependencies() {
		
		for (Dependency dependency : model.getDependencies()) {
			resolveDependency(dependency);
		}
	}
	
	/**
	 * Resolves a single dependency and registers it on the lifecycle state.
	 *
	 * @param dependency the dependency model to resolve
	 */
	public void resolveDependency(Dependency dependency) {
		String ref = dependency.getQualifiedRef();
		IComponentManager refCM = GlobalRegistry.getInstance().find(ref);
		if (refCM == null) {
			throw new IllegalStateException("Dependency not found: " + ref);
		}
		lifecycleState.addDependency(refCM.getLifecycleState(), dependency.getStartType(), dependency.getStopType());
	}


//    public void removeDependency(ComponentManager cm)
//    {
//        lifecycleState.removeDependency(cm.lifecycleState);
//    }

	/**
	 * Transitions the managed component toward {@link LifecycleState#Active}.
	 */
	public void start() {
		lifecycleState.setValue(LifecycleState.Active);
	}

	/**
	 * Transitions the managed component back toward {@link LifecycleState#Deployed}.
	 */
	public void stop() {
		lifecycleState.setValue(LifecycleState.Deployed);
	}

	/**
	 * Instantiates the managed {@link IComponent} implementation class via reflection.
	 */
	public void create() {
		try {
			Class<IComponent> cls = (Class<IComponent>)Class.forName(model.getQualifiedSource());
			component = cls.getDeclaredConstructor().newInstance();
		} catch (Exception e) {
			LOG.error("Failed to create component {}", model.getQualifiedSource(), e);
			errorState.setValue(ErrorState.Failed);
		}
	}

	/**
	 * Applies configured parameters from the model and invokes
	 * {@link IComponent#initialize()}.
	 */
	public void initialize() {
		
		for (Param param : model.getParams()) {
			component.setParam(param.getName(), param.getValue());
		}
		
		component.initialize();
	}

	/**
	 * Injects resolved dependency instances and invokes
	 * {@link IComponent#activate()}.
	 */
	public void activate() {
		
		for (Dependency dependency : model.getDependencies()) {
			String ref = dependency.getQualifiedRef();
			IComponentManager refCM = GlobalRegistry.getInstance().find(ref);
			if (refCM == null) {
				throw new IllegalStateException("Dependency not found: " + ref);
			}
			component.setDependency(ref, refCM.getComponent());
		}
		
		component.activate();
	}

	/**
	 * Invokes {@link IComponent#deactivate()} on the managed component.
	 */
	public void deactivate() {
		component.deactivate();
	}

	/**
	 * Invokes {@link IComponent#deinitialize()} on the managed component.
	 */
	public void deinitialize() {
		component.deinitialize();
	}

//    private bool OnPostActivity(LifecycleState newstate, LifecycleState oldstate)
//    {
//        if (   (newstate > oldstate)
//            && (errorState.Value == ErrorState.Failed)   ) return false;
//
//        return true;
//    }
//
//
//    private void OnErrorTransition()
//    {
//        availabilityIndicator.PrimaryStateSet = (errorState.Value == ErrorState.Failed
//                                   || lifecycleState.Value != LifecycleState.Active);
//    
//        // Auf geänderten Fehlerzustand reagieren...
//    }
//
//
//    private void OnLifecycleTransition()
//    {
//        availabilityIndicator.PrimaryStateSet = (errorState.Value == ErrorState.Failed
//                                    || lifecycleState.Value != LifecycleState.Active);
//
//        // Auf geänderten Zustand im Lebenszyklus reagieren...
//    }
//
//
//    private void OnAITransition()
//    {
//        // Auf geänderten Availability Indicator reagieren...
//    }
}
