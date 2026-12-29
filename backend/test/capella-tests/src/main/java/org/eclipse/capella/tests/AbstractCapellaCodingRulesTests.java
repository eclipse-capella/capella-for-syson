/*******************************************************************************
 * Copyright (c) 2026 Obeo.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *******************************************************************************/
package org.eclipse.capella.tests;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaFieldAccess.AccessType;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.sirius.components.annotations.Builder;
import org.eclipse.sirius.components.annotations.Immutable;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IEditingContextSearchService;
import org.eclipse.sirius.components.tests.architecture.AbstractCodingRulesTests;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.provider.StudioDefaultToolsFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A Capella specific coding rules implementation.
 *
 * @author fbarbin
 */
public abstract class AbstractCapellaCodingRulesTests extends AbstractCodingRulesTests {

    private static final Map<String, String> PERSPECTIVE_PACKAGE_NAME_MAP = Map.of(
            "OA", "operational.analysis",
            "SA", "system.analysis",
            "LA", "logical.architecture",
            "PA", "physical.architecture");

    private static final Set<String> PERSPECTIVE_SERVICE_PACKAGES = Set.of(
            "org.eclipse.capella.model.services.operational.analysis",
            "org.eclipse.capella.model.services.system.analysis",
            "org.eclipse.capella.model.services.logical.architecture",
            "org.eclipse.capella.model.services.physical.architecture");

    private static final String TRANSVERSE_SERVICE_PACKAGE = "org.eclipse.capella.model.services.transverse";

    private static final String WHEN = "When";

    private static final String SHOULD = "Should";

    protected abstract JavaClasses getTestClasses();

    /**
     * Arcadia switches deliberately share dispatch through overridable cases, as EMF switches do.
     * Keep the inherited rule unchanged for every other abstract class.
     */
    @Test
    @Override
    public void abstractClassesShouldNotContainBusinessCode() {
        new AbstractCodingRulesTests() {
            @Override
            protected String getProjectRootPackage() {
                return AbstractCapellaCodingRulesTests.this.getProjectRootPackage();
            }

            @Override
            protected JavaClasses getClasses() {
                return AbstractCapellaCodingRulesTests.this.getClasses().that(DescribedPredicate.describe("are not the Arcadia dispatch base class",
                        javaClass -> !javaClass.getName().equals("org.eclipse.capella.model.transverse.services.AbstractArcadiaSwitch")));
            }
        }.abstractClassesShouldNotContainBusinessCode();
    }

    @Override
    public void noMethodsShouldBeStatic() {
        ArchRule rule = ArchRuleDefinition.noMethods()
                .that()
                .areDeclaredInClassesThat()
                .resideInAPackage(this.getProjectRootPackage())
                .and()
                .areDeclaredInClassesThat()
                .areNotAnnotatedWith(Immutable.class)
                .and()
                .areDeclaredInClassesThat()
                .areNotAssignableTo(Enum.class)
                .and()
                .areDeclaredInClassesThat()
                .areNotAssignableTo(Record.class)
                .and(this.isNotLambda())
                .and(this.isNotSwitchTable())
                .and(this.isNotRecordStaticBuilder())
                .and(this.isNotBuilder())
                .should()
                .beStatic()
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Ensures that private fields are read at least once.
     *
     * @technical-debt this test could be replaced with Checkstyle's {@code UnusedPrivateField} once we move to a version of Checkstyle that supports it ({@code 14.1.0 +}.
     */
    @Test
    public void privateFieldsShouldBeRead() {
        ArchRule rule = ArchRuleDefinition.fields()
                .that()
                .arePrivate()
                .and()
                .doNotHaveModifier(JavaModifier.SYNTHETIC)
                // Final primitive and String fields may be inlined, we skip them to avoid false positives.
                .and(DescribedPredicate.describe("are not potentially inlined constants", field -> !(field.getModifiers().contains(JavaModifier.FINAL)
                        && (field.getRawType().isPrimitive() || field.getRawType().isEquivalentTo(String.class)))))
                .should(new ArchCondition<>("be read") {
                    @Override
                    public void check(JavaField field, ConditionEvents events) {
                        if (field.getAccessesToSelf().stream().noneMatch(access -> access.getAccessType() == AccessType.GET)) {
                            events.add(SimpleConditionEvent.violated(field, field.getFullName() + " is never read"));
                        }
                    }
                })
                .because("private fields should be read; assignments do not count as reads")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that standalone view builder factories are not passed as constructor parameters.
     */
    @Test
    public void noConstructorShouldAcceptViewBuilderFactories() {
        ArchRule rule = ArchRuleDefinition.noConstructors()
                .should()
                .haveRawParameterTypes(DescribedPredicate.describe("contain DiagramBuilders or ViewBuilders", parameterTypes -> parameterTypes.stream()
                        .anyMatch(type -> type.isAssignableTo(DiagramBuilders.class) || type.isAssignableTo(ViewBuilders.class))))
                .because("view builder factories are stateless and should be instantiated by their consumers")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that edges and nodes providers do not directly call services.
     * <p>
     * Services should be referenced in providers via `ServiceMethod.ofX(ServiceClass::serviceMethod)`, but should never be called as part of the view creation process. This check ensures that service
     * classes are focused on representation/semantic data, and do not creep on view creation.
     * </p>
     */
    @Test
    public void noServiceShouldBeCalledInViewProviders() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .resideInAnyPackage("..view.edges..", "..view.nodes..")
                .and()
                .haveSimpleNameEndingWith("Provider")
                .should()
                .callCodeUnitWhere(this.isCallToService())
                .because("view providers should reference Capella model services through ServiceMethod instead of calling them directly")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that a query service ({@code XXXQueryService}) never relies on a mutation service.
     * <p>
     * Query services are read-only services that retrieve information from the semantic data, representation, etc. They shouldn't need mutation-level operations to compute such information. Such
     * dependency usually reveal an architecture issue: either the method doesn't belong to a mutation service, or the query service doesn't need it at all.
     * </p>
     */
    @Test
    public void noQueryServiceShouldUseMutationService() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .haveSimpleNameEndingWith("QueryService")
                .should()
                .dependOnClassesThat()
                .haveSimpleNameEndingWith("MutationService")
                .because("query services should not depend on mutation services")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that graphical drop services do not depend on shared drop services.
     */
    @Test
    public void noGraphicalDropServiceShouldUseRepresentationDropService() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .haveSimpleNameEndingWith("DiagramGraphicalDropService")
                .should()
                .dependOnClassesThat()
                .haveNameMatching(".*RepresentationDropServices?")
                .because("graphical drop orchestration should remain in diagram-specific graphical drop services")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that graphical drop services do not depend directly on SysON's {@code DiagramMutationElementService}.
     * <p>
     * This rule is specific to graphical drop services. Once the remaining Explorer, reveal, and reconnection callers have been migrated, generalize it to enforce {@code IDiagramViewService} usage
     * across all Capella callers so that only {@code DiagramViewService} depends directly on SysON view-manipulation services.
     * </p>
     */
    @Test
    public void noGraphicalDropServiceShouldUseSysONDiagramMutationElementService() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .haveSimpleNameEndingWith("DiagramGraphicalDropService")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.eclipse.syson.diagram.services.DiagramMutationElementService")
                .because("graphical drop services should delegate view manipulation to Capella view services")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that a perspective-level service doesn't have the same name as a transverse service.
     * <p>
     * This rule avoids ambiguous AQL service calls. If two services named `myService` have the same arguments, AQL cannot determine which one to call and will select one in an undeterministic way. It
     * is recommended to suffix perspective-level services with the perspective prefix (e.g. createComponentLA) to prevent this issue.
     */
    @Test
    public void noPerspectiveLevelServiceShouldBeNamedAsTransverseService() {
        Map<String, Set<String>> transverseServiceOwnersByMethodName = this.getClasses().stream()
                .filter(javaClass -> javaClass.getPackageName().equals(TRANSVERSE_SERVICE_PACKAGE))
                .filter(javaClass -> javaClass.getSimpleName().matches(".*Services?"))
                .flatMap(javaClass -> javaClass.getMethods().stream())
                .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                .collect(Collectors.groupingBy(JavaMethod::getName,
                        Collectors.mapping(method -> method.getOwner().getSimpleName(), Collectors.toSet())));

        ArchRule rule = ArchRuleDefinition.methods()
                .that()
                .arePublic()
                .and(this.areDeclaredInPerspectiveLevelService())
                .should(this.haveNameDistinctFromTransverseServices(transverseServiceOwnersByMethodName))
                .because(
                        "perspective-level and transverse services available in the same view should have unambiguous method names; rename the perspective-level method with its perspective suffix, for example createComponentLA")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that public methods in semantic candidate service classes end follow the naming conventions.
     * <p>
     * Services returning semantic candidates should be suffixed with {@code Candidate(s)} to ensure they do not clash with semantic-level services (e.g. {@code getComponentCandidates} doesn't clash
     * with {@code getComponents}). Clashing service names can cause unexpected errors when invoked via the AQL interpreter.
     */
    @Test
    public void semanticCandidatesServicesShouldFollowNamingConvention() {
        ArchRule rule = ArchRuleDefinition.methods()
                .that()
                .arePublic()
                .and()
                .areDeclaredInClassesThat()
                .haveSimpleNameEndingWith("DiagramSemanticCandidatesService")
                .should()
                .haveNameMatching(".*Candidates?")
                .because("semantic candidate service methods should avoid name conflicts with semantic-level services")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that semantic query and mutation services do not access representation-level information, such as the editing context or diagram elements.
     * <p>
     * Services that require these arguments need to be declared in {@code XXXRepresentationQueryService} or {@code XXXRepresentationMutationService}. Note that representation services are harder to
     * test, and should be thin wrappers that delegate to semantic services as soon as possible.
     * </p>
     */
    @Test
    public void noSemanticQueryOrMutationServiceShouldUseRepresentationLevelInformation() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that(this.isSemanticQueryOrMutationService())
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName(IEditingContext.class.getName())
                .orShould()
                .dependOnClassesThat()
                .resideInAnyPackage("org.eclipse.sirius.components.diagrams..",
                        "org.eclipse.sirius.components.tables..",
                        "org.eclipse.sirius.components.forms..",
                        "org.eclipse.sirius.components.trees.."
                        )
                .because("semantic query and mutation services should only access semantic data; use a RepresentationQueryService or RepresentationMutationService when representation-level data is necessary")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    @Test
    public void noClassShouldUseSysONDeleteService() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .doNotHaveFullyQualifiedName("org.eclipse.capella.model.transverse.services.CommonDeletionService")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.eclipse.syson.services.DeleteService")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.eclipse.capella.model.transverse.services.CapellaDeleteService")
                .orShould()
                .callMethodWhere(this.isCallToEcoreDeleteMethod())
                .because("semantic deletion should always be handled by CommonDeletionService#delete")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that no class use {@code getAllContents} or {@code eAllContents}.
     * <p>
     * These methods are performance bottlenecks and should be avoided.
     */
    @Test
    public void noClassShouldUseAllContents() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                // Properties configurers need to attach an IDAdapter to each view element: this is done once when the application starts.
                .doNotHaveFullyQualifiedName("org.eclipse.capella.application.configuration.details.view.CapellaPropertiesConfigurer")
                .and()
                // CapellaDeleteService needs to iterate the content of an element to delete to collect related elements.
                .doNotHaveFullyQualifiedName("org.eclipse.capella.model.transverse.services.CapellaDeleteService")
                .and()
                // View description providers need to attach an IDAdapter to each view element: this is done once when the application starts.
                .areNotAssignableTo("org.eclipse.capella.diagram.common.view.IDiagramViewDescriptionProvider")
                .should()
                .callMethodWhere(this.isCallToEAllContentsMethod())
                .because("all-contents traversal can cause performance issues")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that no class use Sirius Web {@link StudioDefaultToolsFactory}.
     * <p>
     * {@link StudioDefaultToolsFactory} is designed to provide default tools when creating a studio, but its scope has expanded beyond that purpose. In the future, Sirius Web may break this
     * factory, and we should rely on the SysON implementation instead. You can check <a href="https://github.com/eclipse-syson/syson/issues/2452">syson#2452</a> for more information.
     */
    @Test
    public void noClassShouldUseStudioDefaultToolsFactory() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName(StudioDefaultToolsFactory.class.getName())
                .because("default tools should be provided by DiagramDefaultToolsFactory instead of StudioDefaultToolsFactory")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
    }

    /**
     * Checks that semantic test methods follow the naming convention, excluding classes implementing {@link IDiagramTests}.
     * <p>
     * The naming convention is {@code <operation>[<operationContext][When<context>]Should<outcome>}. {@code operationContext} is usually used to add information on the operation being tested (e.g.
     * {@code deleteComponentExchange} when the {@code delete} operation is tested on a component exchange). {@code When} is usually used to provide additional contextual information, (e.g.
     * deleteComponentExchangeWhenPortHasOutDirection). A test should always end with a {@code Should} clause with an outcome.
     * <p>
     * {@code @DisplayName} annotation is not necessary since the method name has to be expressive. Duplicating the information in an annotation adds divergence risk while adding little value.
     */
    @Test
    public void semanticTestMethodsShouldFollowNamingConvention() {
        JavaClasses transverseServiceClasses = new ClassFileImporter().importPackages("org.eclipse.capella.model.transverse.services..");

        Stream<JavaClass> perspectiveSpecificServiceJavaClasses = this.getPerspectiveSpecificServiceClasses();

        Set<String> testableMethodNames = Stream.concat(Stream.of(
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.AbstractArcadiaSwitch"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonQueryService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.ArcadiaElementNameService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonCreationService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonMoveService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonUpdateService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonDeletionService"),
                transverseServiceClasses.get("org.eclipse.capella.model.transverse.services.CommonNamingService")),
                Stream.concat(
                        perspectiveSpecificServiceJavaClasses,
                        this.getClasses().stream()
                                .filter(javaClass -> javaClass.getName().equals("org.eclipse.capella.model.transverse.services.ArcadiaReferenceLabelService")
                                        || javaClass.getName().equals("org.eclipse.capella.application.configuration.explorer.services.CapellaChildCreationService")
                                        || javaClass.getName().equals("org.eclipse.capella.common.view.services.CapellaImagePathsService"))))
                .flatMap(serviceClass -> serviceClass.getMethods().stream())
                .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                .map(JavaMethod::getName)
                .collect(Collectors.toSet());

        ArchRule rule = ArchRuleDefinition.methods()
                .that()
                .areDeclaredInClassesThat()
                .areAssignableTo(AbstractSemanticTests.class)
                .and()
                .areDeclaredInClassesThat()
                .areNotAssignableTo(IDiagramTests.class)
                .and()
                .arePublic()
                .and()
                .areAnnotatedWith(Test.class)
                .should(this.followNamingConvention(testableMethodNames))
                .andShould()
                .notBeAnnotatedWith(DisplayName.class)
                .because("test method names should follow <operation>[When][<context>]Should<outcome> and should be used as their display names")
                .allowEmptyShould(true);

        rule.check(this.getTestClasses());
    }

    /**
     * Checks that diagram test methods follow the semantic test naming convention using their corresponding service's public methods.
     * <p>
     * The service must be the unique production class in the module whose simple name matches the test class name without the {@code Tests} suffix, independently of its package.
     */
    @Test
    public void diagramTestMethodsShouldFollowNamingConvention() {
        ArchRule rule = ArchRuleDefinition.methods()
                .that()
                .areDeclaredInClassesThat()
                .areAssignableTo(IDiagramTests.class)
                .and()
                .arePublic()
                .and()
                .areAnnotatedWith(Test.class)
                .should(this.followDiagramTestNamingConvention())
                .andShould()
                .notBeAnnotatedWith(DisplayName.class)
                .because("diagram test method names should follow <operation>[When][<context>]Should<outcome> using their corresponding service's operations")
                .allowEmptyShould(true);

        rule.check(this.getTestClasses());
    }

    /**
     * Retrieves Perspective specific service classes. They may not be accessible in the classpath of the CodingRuleTest
     * instance.
     *
     * @param transverseServiceClasses
     * @return
     */
    private Stream<JavaClass> getPerspectiveSpecificServiceClasses() {
        JavaClasses perspectiveServiceClasses = new ClassFileImporter().importPackages(PERSPECTIVE_SERVICE_PACKAGES.stream().toList());
        Stream<JavaClass> perspectiveSpecificServiceJavaClasses = Stream.of();
        try {
            perspectiveSpecificServiceJavaClasses = PERSPECTIVE_PACKAGE_NAME_MAP.entrySet().stream().map(entry -> {
                return Stream.of(
                        perspectiveServiceClasses.get("org.eclipse.capella.model.services." + entry.getValue() + "." + entry.getKey() + "MutationService"),
                        perspectiveServiceClasses.get("org.eclipse.capella.model.services." + entry.getValue() + "." + entry.getKey() + "QueryService"));
            }).reduce(Stream::concat).orElse(Stream.of());
        } catch (IllegalArgumentException e) {
        }
        return perspectiveSpecificServiceJavaClasses;
    }

    /**
     * Checks that no class loads an editing context directly.
     * <p>
     * Manually loading an editing context is expensive, and produces an unrelated copy of the user's editing context. This means that changing the content of this editing context won't be reflected
     * in the user explorer, diagram, etc. This may be interesting to compute long-running, offline operations (e.g. indexing a model, or generating a document from a project), but these aren't
     * features we support at the moment in Capella for SysON.
     * </p>
     * <p>
     * Loading editing contexts manually in tests can be tempting to check the content of a model, but it becomes an issue as soon as we want to check the content of representations. If the content of
     * an editing context is required in a test, prefer the pattern relying on {@code ExecuteEditingContextFunctionRunner}, which ensures the editing context is reused if it already exists.
     * </p>
     *
     */
    @Test
    public void noClassShouldLoadEditingContextDirectly() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .should()
                .callMethod(IEditingContextSearchService.class, "findById", String.class)
                .because("loading an editing context creates an expensive, unrelated copy of the user's editing context, there are usually no good reason to do it")
                .allowEmptyShould(true);

        rule.check(this.getClasses());
        rule.check(this.getTestClasses());
    }

    /**
     * Matches calls to the {@code delete} overloads and {@code deleteAll} on {@code EcoreUtil}.
     *
     * @return A predicate used to reject direct calls to EcoreUtil deletion methods
     */
    private DescribedPredicate<JavaMethodCall> isCallToEcoreDeleteMethod() {
        return new DescribedPredicate<>("calls an EcoreUtil deletion method") {
            @Override
            public boolean test(JavaMethodCall javaMethodCall) {
                String targetOwnerName = javaMethodCall.getTargetOwner().getName();
                String targetMethodName = javaMethodCall.getName();
                return "org.eclipse.emf.ecore.util.EcoreUtil".equals(targetOwnerName) && ("delete".equals(targetMethodName) || "deleteAll".equals(targetMethodName));
            }
        };
    }

    private ArchCondition<JavaMethod> haveNameDistinctFromTransverseServices(Map<String, Set<String>> transverseServiceOwnersByMethodName) {
        return new ArchCondition<>("have a name distinct from all transverse service methods") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                String methodName = method.getName();
                if (transverseServiceOwnersByMethodName.containsKey(methodName)) {
                    String transverseServiceOwners = transverseServiceOwnersByMethodName.get(methodName).stream()
                            .sorted()
                            .collect(Collectors.joining(", "));
                    String message = method.getFullName() + " has the same name as a public method in " + transverseServiceOwners;
                    events.add(SimpleConditionEvent.violated(method, message));
                }
            }
        };
    }

    private DescribedPredicate<JavaMethod> areDeclaredInPerspectiveLevelService() {
        return new DescribedPredicate<>("are declared in a perspective-level service") {
            @Override
            public boolean test(JavaMethod method) {
                String ownerPackageName = method.getOwner().getPackageName();
                String ownerSimpleName = method.getOwner().getSimpleName();
                return PERSPECTIVE_SERVICE_PACKAGES.contains(ownerPackageName) && ownerSimpleName.matches("(OA|SA|LA|PA).*Services?");
            }
        };
    }

    private DescribedPredicate<JavaMethodCall> isCallToEAllContentsMethod() {
        return new DescribedPredicate<>("calls an EMF all-contents method") {
            @Override
            public boolean test(JavaMethodCall javaMethodCall) {
                boolean result = false;
                JavaClass targetOwner = javaMethodCall.getTargetOwner();
                String targetMethodName = javaMethodCall.getName();
                if (Objects.equals(targetMethodName, "getAllContents")) {
                    result = Objects.equals(targetOwner.getName(), "org.eclipse.emf.ecore.util.EcoreUtil")
                            || targetOwner.isAssignableTo("org.eclipse.emf.ecore.resource.ResourceSet")
                            || targetOwner.isAssignableTo("org.eclipse.emf.ecore.resource.Resource");
                } else if (Objects.equals(targetMethodName, "eAllContents")) {
                    result = targetOwner.isAssignableTo("org.eclipse.emf.ecore.EObject");
                }
                return result;
            }
        };
    }

    /**
     * Matches semantic query and mutation services while excluding their representation-level counterparts.
     *
     * @return A predicate used to identify semantic service classes
     */
    private DescribedPredicate<JavaClass> isSemanticQueryOrMutationService() {
        return new DescribedPredicate<>("are semantic query or mutation services") {
            @Override
            public boolean test(JavaClass javaClass) {
                String simpleName = javaClass.getSimpleName();
                boolean isQueryOrMutationService = simpleName.contains("QueryService") || simpleName.contains("MutationService");
                boolean isRepresentationService = simpleName.contains("RepresentationQueryService") || simpleName.contains("RepresentationMutationService") || simpleName.contains("View");
                return isQueryOrMutationService && !isRepresentationService;
            }
        };
    }

    /**
     * Matches method and constructor calls to the Capella model services module. ArchUnit represents method references
     * separately, so calls such as {@code ServiceMethod.of0(CommonQueryService::getComponentExchanges)} are not
     * matched by this predicate.
     *
     * @return A predicate used to reject direct service calls
     */
    private DescribedPredicate<JavaCall<?>> isCallToService() {
        return new DescribedPredicate<>("calls a Capella model service") {
            @Override
            public boolean test(JavaCall<?> javaCall) {
                return javaCall.getTargetOwner().getPackageName().startsWith("org.eclipse.capella.model.services.");
            }
        };
    }

    /**
     * Lambda are compiled as hidden static methods named lambda$XXX. This method will help detect them and ignore them.
     *
     * @return A predicate which will help us ignore lambda methods
     */
    private DescribedPredicate<JavaMethod> isNotLambda() {
        return new DescribedPredicate<>("is not a lambda") {
            @Override
            public boolean test(JavaMethod javaMethod) {
                return !(javaMethod.getName().startsWith("lambda$") || javaMethod.getName().startsWith("Lambda$"));
            }
        };
    }

    /**
     * Some switch can be compiled as hidden static methods named $SWITCH_TABLE$. This predicate will help detect them
     * and ignore them.
     *
     * @return A predicate which help us ignore switch expressions
     */
    private DescribedPredicate<JavaMethod> isNotSwitchTable() {
        return new DescribedPredicate<>("is not a switch table (whatever that is...)") {
            @Override
            public boolean test(JavaMethod javaMethod) {
                return !javaMethod.getFullName().contains("$SWITCH_TABLE$");
            }
        };
    }

    /**
     * Used to detect that the static method is not defined in a record and does not return the same record.
     *
     * @return A predicate used to ignore some static methods
     */
    private DescribedPredicate<JavaMethod> isNotRecordStaticBuilder() {
        return new DescribedPredicate<>("is not an alternate builder in a record") {
            @Override
            public boolean test(JavaMethod javaMethod) {
                return !(javaMethod.getOwner().isRecord() && javaMethod.getRawReturnType().equals(javaMethod.getOwner()));
            }
        };
    }

    /**
     * Used to detect that the static method is not returning a type annotated with @Builder.
     *
     * @return A predicate used to ignore some static methods
     */
    private DescribedPredicate<JavaMethod> isNotBuilder() {
        return new DescribedPredicate<>("is not returning a type annotated with @Builder") {
            @Override
            public boolean test(JavaMethod javaMethod) {
                return !(javaMethod.getRawReturnType().isAnnotatedWith(Builder.class) || javaMethod.getRawReturnType().getSimpleName().endsWith("Builder"));
            }
        };
    }

    private ArchCondition<JavaMethod> followDiagramTestNamingConvention() {
        return new ArchCondition<>("follow the test method naming convention for the corresponding service") {
            @Override
            public void check(JavaMethod testMethod, ConditionEvents events) {
                String serviceClassName = testMethod.getOwner().getSimpleName().replaceFirst("Tests$", "");
                List<JavaClass> serviceClasses = AbstractCapellaCodingRulesTests.this.getClasses().stream()
                        .filter(javaClass -> javaClass.getSimpleName().equals(serviceClassName))
                        .toList();
                if (serviceClasses.size() != 1) {
                    events.add(SimpleConditionEvent.violated(testMethod, testMethod.getOwner().getName()
                            + " must have exactly one corresponding service class named " + serviceClassName + " in the module, but found " + serviceClasses.size()));
                } else {
                    Set<String> testableMethodNames = serviceClasses.getFirst().getMethods().stream()
                            .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                            .map(JavaMethod::getName)
                            .collect(Collectors.toSet());
                    AbstractCapellaCodingRulesTests.this.followNamingConvention(testableMethodNames).check(testMethod, events);
                }
            }
        };
    }

    private ArchCondition<JavaMethod> followNamingConvention(Set<String> testableMethodNames) {
        return new ArchCondition<>("follow the test method naming convention") {
            @Override
            public void check(JavaMethod testMethod, ConditionEvents events) {
                AbstractCapellaCodingRulesTests.this.findNamingViolation(testMethod.getName(), testableMethodNames)
                        .ifPresent(message -> events.add(SimpleConditionEvent.violated(testMethod, testMethod.getFullName() + " " + message)));
            }
        };
    }

    private Optional<String> findNamingViolation(String testMethodName, Set<String> testableMethodNames) {
        Optional<String> result = Optional.empty();
        int shouldIndex = testMethodName.indexOf(SHOULD);
        if (shouldIndex < 0) {
            result = Optional.of("does not contain the mandatory Should clause");
        } else if (shouldIndex == 0 || shouldIndex + SHOULD.length() == testMethodName.length()) {
            result = Optional.of("must have an operation before Should and an outcome after it");
        } else if (testMethodName.indexOf(SHOULD, shouldIndex + SHOULD.length()) >= 0) {
            result = Optional.of("contains more than one Should clause");
        } else {
            boolean startsWithTestableMethodName = testableMethodNames.stream().anyMatch(testMethodName::startsWith);
            if (!startsWithTestableMethodName) {
                result = Optional.of("does not start with a public method name of a supported service");
            } else {
                int whenIndex = testMethodName.indexOf(WHEN);
                if (whenIndex > shouldIndex) {
                    result = Optional.of("has a When clause after its Should clause");
                } else if (whenIndex >= 0 && testMethodName.indexOf(WHEN, whenIndex + WHEN.length()) >= 0) {
                    result = Optional.of("contains more than one When clause");
                } else if (whenIndex >= 0 && whenIndex + WHEN.length() == shouldIndex) {
                    result = Optional.of("has a When clause without a context");
                }
            }
        }
        return result;
    }

}
