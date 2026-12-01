# escframework
The escframework is a universal Java communication framework consisting of the **Event**, **State**, and **Component** frameworks (plus distributed **Node** management).

## Modules
* **Event framework (`de.gwasch.code.escframework.events`):** Event/action model, composable processor networks (`Scheduler`, `Dispatcher`, `Executor`, `Initializer`, `TimerHandler`, `ManagedThread`, `Inlet`), standard composite actions (`SequenceAction`, `ParallelAction`, `LoopAction`, `TransAction`, `TimerAction`, `PushAction`), and CEP-style `PatternMatcher`.
* **State framework (`de.gwasch.code.escframework.states`):** State-oriented programming with `SimpleState`, `AggregateState`, `MaskedState`, `SwitchedState`, `StrivingState`, `ISState`, `SharedISState`, arithmetic/function states, transition modes (`DirectTransitionMode`, `SequentialTransitionMode`), and transactional rollback (`State#setTransactionMode`).
* **Component framework (`de.gwasch.code.escframework.components`):** Dynamic-proxy components with `@Service`, `@Extension`, `@Expansion`, `@Base`, `@Core`, `@Client`, `@Thiz`, `@Asterisk`, `@Tick`, CEP rule annotations (`@After`, `@Delay`, `@Less`, `@More`, `@Within`), and multiple dispatch.
* **Node package (`de.gwasch.code.escframework.node`):** XML-configured node lifecycle management, local/remote/global component registries, filtered socket serialization (`NodeSerializationFilter`), and remote component lifecycle control.

## Maven Dependency
```xml
<dependency>
    <groupId>de.gwasch.code.escframework</groupId>
    <artifactId>escframework</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Build & Verification
Requires JDK 20+ and Maven 3.9+ (with `de.gwasch.code.parent:parent:1.0.0` installed locally):
```bash
mvn test
mvn install
```

### Eclipse Import
* Open Eclipse IDE for Java Developers and open the *Git Repositories* view
* Clone `https://github.com/chrissilb/escframework.git` (and `https://github.com/chrissilb/parent.git`)
* Import as Maven projects (`Import Projects...`)
* Right-click `pom.xml` -> `Run As` -> `Maven install`

## Usage
See Demonstrators:
* https://github.com/chrissilb/demothreadpool (Event framework)
* https://github.com/chrissilb/demostates (State framework)
* https://github.com/chrissilb/democomponentmanager (State & Node framework)
* https://github.com/chrissilb/demolibrary (Component framework)
* https://github.com/chrissilb/demoproductionsystem (Component framework)

For further information see https://gwasch.de/escframework.php - "Folien" (only available in German so far).

## Next Development Steps
* Provide example for `UndoAction` and `SequenceAction`/`ParallelAction`/`LoopAction`
* Provide `autoDelegate` for `@Extension`
* Provide inheritance of extensions
* Provide transparent remote service proxies
* Provide Garbage Collection for components
* Provide `ManagedThreadPushAction`
* Installation and user guide
* Publish to Maven Central

## Contribution
If YOU like to contribute to the project this is what you could do:
* The escframework should be also provided in other programming languages, e.g. C++, C#, Python. This should not be done manually but AI-supported.
* The escframework should support web development.
* The slides on [gwasch.de](https://gwasch.de) should be translated from German into English. This should not be done manually but AI-supported, finally into as many languages as possible.
* Test the framework and report bugs.

Thank you very much!
