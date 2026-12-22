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
package org.eclipse.capella.model.transverse.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;

import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FeatureTyping;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests the common semantic element query service.
 *
 * @author Jerome Gout
 */
public class CommonQueryServiceTests extends AbstractSemanticTests {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    @Test
    public void canCreateFunctionalChainSuccessionShouldRequireAFunctionalChainAndOwnedPerformancesOrControlNodes() {
        var creationService = new CommonCreationService();
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = creationService.createFunctionalChain(root, List.of());
        var otherChain = creationService.createFunctionalChain(root, List.of());
        var function = creationService.createFunction(root);
        var source = creationService.createFunctionalChainInvolvementFunction(chain, function);
        var target = creationService.createFunctionalChainInvolvementFunction(chain, function);
        var foreignPerformance = creationService.createFunctionalChainInvolvementFunction(otherChain, function);
        var decision = SysmlFactory.eINSTANCE.createDecisionNode();
        var localAction = SysmlFactory.eINSTANCE.createActionUsage();
        var mutationService = new MetamodelMutationElementService();
        mutationService.addChildInParent(chain, decision);
        mutationService.addChildInParent(chain, localAction);

        assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(chain, source, target)).isTrue();
        assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(chain, source, decision)).isTrue();
        assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(chain, decision, target)).isTrue();
        assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(root, source, target)).isFalse();
        for (var invalidEndpoint : List.of(foreignPerformance, localAction)) {
            assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(chain, invalidEndpoint, target)).isFalse();
            assertThat(this.commonQueryService.canCreateFunctionalChainSuccession(chain, source, invalidEndpoint)).isFalse();
        }
    }

    @Test
    public void isMissionShouldRecognizeOnlyArcadiaMissions() {
        var creationService = new CommonCreationService();
        var capabilities = this.capellaModel.getSystemAnalysisPerspective().getCapabilitiesPackage().getElement();
        var mission = creationService.createMission(capabilities);
        var capability = creationService.createCapability(capabilities);

        assertThat(this.commonQueryService.isMission(mission)).isTrue();
        assertThat(this.commonQueryService.isMission(capability)).isFalse();
        assertThat(this.commonQueryService.isMission(SysmlFactory.eINSTANCE.createOccurrenceUsage())).isFalse();
        assertThat(this.commonQueryService.isMission(capabilities)).isFalse();
    }

    @Test
    public void isDataPackageShouldRecognizeOnlyDataPackages() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        assertThat(this.commonQueryService.isDataPackage(perspective.getDataPackage().getElement())).isTrue();
        assertThat(this.commonQueryService.isDataPackage(perspective.getInterfacesPackage().getElement())).isFalse();
        var function = new CommonCreationService().createFunction(perspective.getFunctionsPackage().getRootFunction().getElement());
        function.setDeclaredName(CommonQueryService.DATA_PACKAGE);
        assertThat(this.commonQueryService.isDataPackage(function)).isFalse();
    }

    @Test
    public void isInterfacesPackageShouldRecognizeOnlyInterfacesPackages() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        assertThat(this.commonQueryService.isInterfacesPackage(perspective.getInterfacesPackage().getElement())).isTrue();
        assertThat(this.commonQueryService.isInterfacesPackage(perspective.getDataPackage().getElement())).isFalse();
        var function = new CommonCreationService().createFunction(perspective.getFunctionsPackage().getRootFunction().getElement());
        function.setDeclaredName(CommonQueryService.INTERFACES_PACKAGE);
        assertThat(this.commonQueryService.isInterfacesPackage(function)).isFalse();
    }

    @Test
    public void isFunctionSubPackageShouldRecognizeRenamedDescendantsOnly() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var root = perspective.getFunctionsPackage().getElement();
        var pkg = new CommonCreationService().createPackage(perspective.getFunctionsPackage().getRootFunction().getElement());
        pkg.setDeclaredName("Renamed");
        assertThat(this.commonQueryService.isFunctionSubPackage(root)).isFalse();
        assertThat(this.commonQueryService.isFunctionSubPackage(pkg)).isTrue();
        assertThat(this.commonQueryService.isFunctionSubPackage(perspective.getStructurePackage().getElement())).isFalse();
        assertThat(this.commonQueryService.isFunctionSubPackage(perspective.getFunctionsPackage().getRootFunction().getElement())).isFalse();
        var unrelated = SysmlFactory.eINSTANCE.createPackage();
        unrelated.setDeclaredName("Functions");
        assertThat(this.commonQueryService.isFunctionSubPackage(unrelated)).isFalse();
    }

    @Test
    public void getMissionsShouldReturnMissionsRegardlessOfPerspectiveIncludingNestedPackages() {
        var creationService = new CommonCreationService();
        var capabilitiesPackage = this.capellaModel.getSystemAnalysisPerspective().getCapabilitiesPackage().getElement();
        var mission = creationService.createMission(capabilitiesPackage);
        var subPackage = SysmlFactory.eINSTANCE.createPackage();
        var mutationService = new MetamodelMutationElementService();
        mutationService.addChildInParent(capabilitiesPackage, subPackage);
        var nestedMission = creationService.createMission(subPackage);
        var capability = creationService.createCapability(capabilitiesPackage);
        var unrelatedOccurrence = SysmlFactory.eINSTANCE.createOccurrenceUsage();
        mutationService.addChildInParent(capabilitiesPackage, unrelatedOccurrence);
        var otherPerspectiveMission = creationService.createMission(this.capellaModel.getOperationalAnalysisPerspective().getCapabilitiesPackage().getElement());

        assertThat(this.commonQueryService.getMissions(capabilitiesPackage)).containsExactlyInAnyOrder(mission, nestedMission, otherPerspectiveMission);
        assertThat(this.commonQueryService.getCapabilities(capabilitiesPackage)).contains(capability).doesNotContain(mission, nestedMission);
    }

    @ParameterizedTest
    @EnumSource(value = FeatureDirectionKind.class, names = { "IN", "OUT" })
    public void getFunctionPortExchangeItemsShouldReturnSingleAndMultipleBindings(FeatureDirectionKind direction) {
        var creationService = new CommonCreationService();
        var updateService = new CommonUpdateService();
        var function = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var port = creationService.createFunctionPort(function, direction);
        var interfaces = this.capellaModel.getLogicalArchitecturePerspective().getInterfacesPackage().getElement();
        var firstItem = creationService.createNewExchangeItem(interfaces);
        var nestedPackage = SysmlFactory.eINSTANCE.createPackage();
        new MetamodelMutationElementService().addChildInParent(interfaces, nestedPackage);
        var secondItem = creationService.createNewExchangeItem(nestedPackage);

        assertThat(this.commonQueryService.getFunctionPortExchangeItems(port)).isEmpty();

        updateService.setFunctionPortExchangeItems(port, firstItem);
        assertThat(this.commonQueryService.getFunctionPortExchangeItems(port)).containsExactly(firstItem);

        updateService.setFunctionPortExchangeItems(port, List.of(firstItem, secondItem));
        assertThat(this.commonQueryService.getFunctionPortExchangeItems(port)).containsExactly(firstItem, secondItem);
    }

    @Test
    public void getFunctionPortExchangeItemsWhenPortIsReferenceUsageShouldReturnBindings() {
        var function = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var port = SysmlFactory.eINSTANCE.createReferenceUsage();
        port.setDirection(FeatureDirectionKind.OUT);
        new MetamodelMutationElementService().addChildInParent(function, port);
        new ArcadiaLibraryServices().typeWithExchangeItem(port);
        var item = new CommonCreationService().createNewExchangeItem(this.capellaModel.getLogicalArchitecturePerspective().getInterfacesPackage().getElement());
        new CommonUpdateService().setFunctionPortExchangeItems(port, item);

        assertThat(this.commonQueryService.getFunctionPortExchangeItems(port)).containsExactly(item);
        assertThat(this.commonQueryService.getFunctionPortExchangeItems(item)).isEmpty();
        assertThat(this.commonQueryService.getFunctionPortExchangeItems(function)).isEmpty();
    }

    @Test
    public void getFunctionPortExchangeItemsShouldIgnoreUnrelatedValuesAndOtherPerspectives() {
        var creationService = new CommonCreationService();
        var function = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var port = creationService.createFunctionPort(function, FeatureDirectionKind.IN);
        var item = creationService.createNewExchangeItem(this.capellaModel.getLogicalArchitecturePerspective().getInterfacesPackage().getElement());
        var otherPerspectiveItem = creationService.createNewExchangeItem(this.capellaModel.getSystemAnalysisPerspective().getInterfacesPackage().getElement());
        var outsideInterfacesItem = creationService.createNewExchangeItem(function.getOwner());
        var literalValue = SysmlFactory.eINSTANCE.createFeatureValue();
        literalValue.getOwnedRelatedElement().add(SysmlFactory.eINSTANCE.createLiteralBoolean());
        port.getOwnedRelationship().add(literalValue);
        for (var referencedFeature : List.of(function, otherPerspectiveItem, outsideInterfacesItem, item, item)) {
            var value = SysmlFactory.eINSTANCE.createFeatureValue();
            var expression = SysmlFactory.eINSTANCE.createFeatureReferenceExpression();
            var membership = SysmlFactory.eINSTANCE.createMembership();
            membership.setMemberElement(referencedFeature);
            expression.getOwnedRelationship().add(membership);
            value.getOwnedRelatedElement().add(expression);
            port.getOwnedRelationship().add(value);
        }

        assertThat(this.commonQueryService.getFunctionPortExchangeItems(port)).containsExactly(item);
        assertThat(port.getOwnedRelationship()).contains(literalValue);
    }

    @Test
    public void getRequirementsShouldIncludeNativeRequirementsFromTheSamePerspective() {
        var creationService = new CommonCreationService();
        var logicalContext = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var first = creationService.createRequirement(logicalContext);
        var second = creationService.createRequirement(logicalContext);
        var otherPerspective = creationService.createRequirement(this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement());

        assertThat(this.commonQueryService.getRequirements(logicalContext)).contains(first, second).doesNotContain(otherPerspective);
        assertThat(this.commonQueryService.isRequirement(first)).isTrue();
        assertThat(this.commonQueryService.isRequirement(logicalContext)).isFalse();
    }

    @Test
    public void getRealizableElementsShouldFollowCandidateRetypingAndRejectUntypedSource() {
        var creationService = new CommonCreationService();
        var source = creationService.createComponent(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        var candidate = creationService.createComponent(this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement());
        var typing = candidate.getOwnedRelationship().stream().filter(FeatureTyping.class::isInstance).map(FeatureTyping.class::cast).findFirst().orElseThrow();
        var originalType = typing.getType();
        assertThat(this.commonQueryService.getRealizableElements(source)).contains(candidate);

        typing.setType(null);

        assertThat(this.commonQueryService.getRealizableElements(source)).doesNotContain(candidate);
        typing.setType(originalType);
        assertThat(this.commonQueryService.getRealizableElements(source)).contains(candidate);
        source.getOwnedRelationship().stream().filter(FeatureTyping.class::isInstance).map(FeatureTyping.class::cast).forEach(sourceTyping -> sourceTyping.setType(null));
        assertThat(this.commonQueryService.getRealizableElements(source)).isEmpty();
    }

    @Test
    public void getComponentsWhenIndexInstalledShouldPreserveCandidatesAfterRetyping() {
        var creationService = new CommonCreationService();
        var parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var first = creationService.createComponent(parent);
        creationService.createComponent(parent);
        var expected = this.commonQueryService.getComponents(parent);
        var resourceSet = parent.eResource().getResourceSet();
        var adapter = new ArcadiaElementContentAdapter(resourceSet);
        resourceSet.eAdapters().add(adapter);
        try {
            assertThat(this.commonQueryService.getComponents(parent)).containsExactlyInAnyOrderElementsOf(expected);
            var typing = first.getOwnedRelationship().stream().filter(FeatureTyping.class::isInstance).map(FeatureTyping.class::cast).findFirst().orElseThrow();
            var type = typing.getType();
            typing.setType(null);
            assertThat(this.commonQueryService.getComponents(parent)).doesNotContain(first);
            typing.setType(type);
            assertThat(this.commonQueryService.getComponents(parent)).containsExactlyInAnyOrderElementsOf(expected);
        } finally {
            resourceSet.eAdapters().remove(adapter);
        }
    }

    @Test
    public void getAllocatedFunctionsWhenIndexInstalledShouldResolvePerformedFunction() {
        var creationService = new CommonCreationService();
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var component = creationService.createComponent(perspective.getStructurePackage().getElement());
        var function = creationService.createFunction(perspective.getFunctionsPackage().getRootFunction().getElement());
        var resourceSet = component.eResource().getResourceSet();
        var adapter = new ArcadiaElementContentAdapter(resourceSet);
        resourceSet.eAdapters().add(adapter);
        try {
            new CommonUpdateService().setPerformAction(component, function);
            assertThat(this.commonQueryService.getAllocatedFunctions(component)).containsExactly(function);
        } finally {
            resourceSet.eAdapters().remove(adapter);
        }
    }

    @Test
    public void isFunctionPortWhenIndexInstalledShouldRecognizeArcadiaExchangeItemInFunction() {
        var creationService = new CommonCreationService();
        var parent = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var resourceSet = parent.eResource().getResourceSet();
        var adapter = new ArcadiaElementContentAdapter(resourceSet);
        resourceSet.eAdapters().add(adapter);
        try {
            var port = creationService.createFunctionPort(parent, FeatureDirectionKind.IN);
            var exchangeItem = creationService.createNewExchangeItem(this.commonQueryService.getFunctionsPackage(parent).orElseThrow());
            assertThat(adapter.getType(port)).contains(CommonQueryService.ARCADIA_PREFIX + CommonQueryService.ARCADIA_EXCHANGE_ITEM);
            assertThat(this.commonQueryService.isFunctionPort(port)).isTrue();
            assertThat(this.commonQueryService.isFunctionPort(exchangeItem)).isFalse();
            assertThat(this.commonQueryService.getExchangeItems(parent)).contains(port, exchangeItem);
        } finally {
            resourceSet.eAdapters().remove(adapter);
        }
    }

    @Test
    public void getArcadiaPerspectivePackageShouldReturnTheRequestedPerspectivePackage() {
        var context = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var expected = this.capellaModel.getSystemAnalysisPerspective().getElement();

        var result = this.commonQueryService.getArcadiaPerspectivePackage(context, ArcadiaEngineeringPerspective.SystemAnalysis);

        assertThat(result).contains(expected);
    }

    @Test
    public void getRealizableElementsShouldOnlyReturnMatchingFunctionsFromPreviousPerspective() {
        var source = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var expected = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var earlier = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var later = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        assertThat(this.commonQueryService.getRealizableElements(source))
                .contains(expected)
                .doesNotContain(earlier, source, later);
    }

    @Test
    public void getRealizableElementsShouldBeEmptyForOperationalAnalysis() {
        var source = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();

        assertThat(this.commonQueryService.getRealizableElements(source)).isEmpty();
    }

    @Test
    public void getRealizableElementsWhenSourceIsActorShouldOnlyReturnActors() {
        var creationService = new CommonCreationService();
        var source = creationService.createActor(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        var targetPackage = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var actor = creationService.createActor(targetPackage);
        var component = creationService.createComponent(targetPackage);

        assertThat(this.commonQueryService.getRealizableElements(source)).contains(actor).doesNotContain(component);
    }

    @Test
    public void getRealizableElementsWhenSourceIsComponentShouldExcludeActors() {
        var creationService = new CommonCreationService();
        var source = creationService.createComponent(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        var targetPackage = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var actor = creationService.createActor(targetPackage);
        var component = creationService.createComponent(targetPackage);

        assertThat(this.commonQueryService.getRealizableElements(source)).contains(component).doesNotContain(actor);
    }

    @Test
    public void getRealizableElementsWhenSourceIsFunctionPortShouldExcludeExchangeItemsOutsideFunctions() {
        var creationService = new CommonCreationService();
        var logicalFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var sourcePort = creationService.createFunctionPort(logicalFunction, FeatureDirectionKind.IN);
        var candidatePort = creationService.createFunctionPort(systemFunction, FeatureDirectionKind.IN);
        var targetPackage = this.commonQueryService.getFunctionsPackage(systemFunction).orElseThrow();
        var exchangeItem = creationService.createNewExchangeItem(targetPackage);
        exchangeItem.setDirection(FeatureDirectionKind.IN);

        assertThat(this.commonQueryService.getRealizableElements(sourcePort))
                .contains(candidatePort)
                .doesNotContain(exchangeItem);
    }

    private static Stream<Arguments> getRealizableElementsForPortsShouldRespectDirectionCompatibility() {
        return Stream.of(
                Arguments.of(FeatureDirectionKind.IN, FeatureDirectionKind.IN, true),
                Arguments.of(FeatureDirectionKind.IN, FeatureDirectionKind.OUT, false),
                Arguments.of(FeatureDirectionKind.IN, FeatureDirectionKind.INOUT, true),
                Arguments.of(FeatureDirectionKind.IN, null, true),
                Arguments.of(FeatureDirectionKind.OUT, FeatureDirectionKind.IN, false),
                Arguments.of(FeatureDirectionKind.OUT, FeatureDirectionKind.OUT, true),
                Arguments.of(FeatureDirectionKind.OUT, FeatureDirectionKind.INOUT, true),
                Arguments.of(FeatureDirectionKind.OUT, null, true),
                Arguments.of(FeatureDirectionKind.INOUT, FeatureDirectionKind.IN, true),
                Arguments.of(FeatureDirectionKind.INOUT, FeatureDirectionKind.OUT, true),
                Arguments.of(FeatureDirectionKind.INOUT, FeatureDirectionKind.INOUT, true),
                Arguments.of(FeatureDirectionKind.INOUT, null, true),
                Arguments.of(null, FeatureDirectionKind.IN, true),
                Arguments.of(null, FeatureDirectionKind.OUT, true),
                Arguments.of(null, FeatureDirectionKind.INOUT, true),
                Arguments.of(null, null, true));
    }

    @ParameterizedTest
    @MethodSource
    public void getRealizableElementsForPortsShouldRespectDirectionCompatibility(FeatureDirectionKind sourceDirection, FeatureDirectionKind candidateDirection, boolean compatible) {
        var creationService = new CommonCreationService();
        var logicalFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        // we cannot pass directly direction variables to createFunctionPort because null value which would raise an NPE.
        var sourceFunctionPort = creationService.createFunctionPort(logicalFunction, FeatureDirectionKind.IN);
        var candidateFunctionPort = creationService.createFunctionPort(systemFunction, FeatureDirectionKind.IN);
        // setDirection allows to unset the direction with a null value.
        sourceFunctionPort.setDirection(sourceDirection);
        candidateFunctionPort.setDirection(candidateDirection);
        var logicalComponent = creationService.createComponent(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        var systemComponent = creationService.createComponent(this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement());
        var sourceComponentPort = creationService.createComponentPort(logicalComponent, FeatureDirectionKind.IN);
        var candidateComponentPort = creationService.createComponentPort(systemComponent, FeatureDirectionKind.IN);
        sourceComponentPort.setDirection(sourceDirection);
        candidateComponentPort.setDirection(candidateDirection);

        assertThat(this.commonQueryService.getRealizableElements(sourceFunctionPort).contains(candidateFunctionPort)).isEqualTo(compatible);
        assertThat(this.commonQueryService.getRealizableElements(sourceComponentPort).contains(candidateComponentPort)).isEqualTo(compatible);
    }


    @Test
    public void getRealizableElementsWhenSourceIsFunctionalExchangeShouldExcludeFunctions() {
        var creationService = new CommonCreationService();
        var logicalRoot = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemRoot = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var logicalSource = creationService.createFunction(logicalRoot);
        var logicalTarget = creationService.createFunction(logicalRoot);
        var systemSource = creationService.createFunction(systemRoot);
        var systemTarget = creationService.createFunction(systemRoot);
        var logicalExchange = creationService.createFunctionalExchange(logicalSource, logicalTarget);
        var systemExchange = creationService.createFunctionalExchange(systemSource, systemTarget);

        assertThat(logicalExchange).isNotNull();
        assertThat(systemExchange).isNotNull();
        assertThat(this.commonQueryService.getRealizableElements(logicalExchange))
                .contains(systemExchange)
                .doesNotContain(systemRoot, systemSource, systemTarget);
    }

}
