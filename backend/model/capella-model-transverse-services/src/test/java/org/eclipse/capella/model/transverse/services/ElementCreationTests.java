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
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.FeatureChaining;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.ItemUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.Subsetting;
import org.eclipse.syson.sysml.SuccessionAsUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.TransitionFeatureKind;
import org.eclipse.syson.sysml.TransitionFeatureMembership;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;
import org.eclipse.syson.sysml.metamodel.services.MetamodelQueryElementService;
import org.junit.jupiter.api.Test;

/**
 * Tests the creation of semantic elements.
 *
 * @author gdaniel
 */
public class ElementCreationTests extends AbstractSemanticTests {

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonUpdateService commonUpdateService = new CommonUpdateService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    @Test
    public void createFunctionalChainSuccessionShouldConnectPerformancesWithoutExchangesInEveryPerspective() {
        Stream.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())
                .forEach(perspective -> {
                    var root = perspective.getFunctionsPackage().getRootFunction().getElement();
                    var chain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var sourceFunction = this.commonCreationService.createFunction(root);
                    var targetFunction = this.commonCreationService.createFunction(root);
                    var source = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, sourceFunction);
                    var target = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, targetFunction);

                    var succession = this.commonUpdateService.createFunctionalChainSuccession(chain, source, target);

                    this.assertSuccession(succession, chain, source, target);
                    assertThat(chain.getOwnedFeature()).containsExactly(source, target, succession);
                    assertThat(sourceFunction.getOwner()).isSameAs(root);
                    assertThat(targetFunction.getOwner()).isSameAs(root);
                });
    }

    @Test
    public void createFunctionalChainSuccessionShouldPreserveExistingLinksAndDistinguishOccurrencesOfTheSameFunction() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var function = this.commonCreationService.createFunction(root);
        var firstOccurrence = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
        var secondOccurrence = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);

        var firstSuccession = this.commonUpdateService.createFunctionalChainSuccession(chain, firstOccurrence, secondOccurrence);
        var secondSuccession = this.commonUpdateService.createFunctionalChainSuccession(chain, secondOccurrence, firstOccurrence);

        this.assertSuccession(firstSuccession, chain, firstOccurrence, secondOccurrence);
        this.assertSuccession(secondSuccession, chain, secondOccurrence, firstOccurrence);
        assertThat(secondSuccession.getElementId()).isNotEqualTo(firstSuccession.getElementId());
        assertThat(chain.getOwnedFeature()).containsExactly(firstOccurrence, secondOccurrence, firstSuccession, secondSuccession);
    }

    @Test
    public void createFunctionalChainSuccessionShouldConnectReferencedChainsAndPreserveTheirContents() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var referencedChain = this.commonCreationService.createFunctionalChain(root, List.of());
        var source = this.commonCreationService.createFunctionalChainInvolvement(chain, referencedChain);
        var function = this.commonCreationService.createFunction(root);
        var target = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
        var internalPerformance = this.commonCreationService.createFunctionalChainInvolvementFunction(referencedChain, function);
        var originalRelationships = List.copyOf(referencedChain.getOwnedRelationship());

        var succession = this.commonUpdateService.createFunctionalChainSuccession(chain, source, target);

        this.assertSuccession(succession, chain, source, target);
        assertThat(referencedChain.getOwnedRelationship()).containsExactlyElementsOf(originalRelationships);
        assertThat(referencedChain.getOwnedFeature()).containsExactly(internalPerformance);
    }

    @Test
    public void createFunctionalChainGuardedSuccessionShouldOwnTheGuardAndConnectDecisionToPerformanceInEveryPerspective() {
        Stream.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())
                .forEach(perspective -> {
                    var root = perspective.getFunctionsPackage().getRootFunction().getElement();
                    var chain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var decision = SysmlFactory.eINSTANCE.createDecisionNode();
                    new MetamodelMutationElementService().addChildInParent(chain, decision);
                    var function = this.commonCreationService.createFunction(root);
                    var target = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
                    var guard = SysmlFactory.eINSTANCE.createLiteralBoolean();
                    guard.setValue(true);

                    var transition = this.commonUpdateService.createFunctionalChainGuardedSuccession(chain, decision, target, guard);

                    assertThat(transition.getOwner()).isSameAs(chain);
                    assertThat(transition.getElementId()).isNotBlank();
                    assertThat(transition.getSource()).isSameAs(decision);
                    assertThat(transition.getTarget()).isSameAs(target);
                    assertThat(transition.getGuardExpression()).containsExactly(guard);
                    assertThat(guard.getOwner()).isSameAs(transition);
                    assertThat(guard.isValue()).isTrue();
                    assertThat(guard.getOwningMembership()).isInstanceOfSatisfying(TransitionFeatureMembership.class,
                            membership -> assertThat(membership.getKind()).isEqualTo(TransitionFeatureKind.GUARD));
                    var succession = transition.getSuccession();
                    assertThat(succession.getOwner()).isSameAs(transition);
                    assertThat(succession.getElementId()).isNotBlank().isNotEqualTo(transition.getElementId());
                    assertThat(new MetamodelQueryElementService().getConnectorSource(succession)).isSameAs(decision);
                    assertThat(new MetamodelQueryElementService().getConnectorTarget(succession)).containsExactly(target);
                    assertThat(chain.getOwnedFeature()).containsExactly(decision, target, transition);
                    assertThat(target.getOwner()).isSameAs(chain);
                    assertThat(function.getOwner()).isSameAs(root);
                });
    }

    @Test
    public void createFunctionalChainGuardedSuccessionShouldPreserveExistingSequencingAndExpressionReferences() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var function = this.commonCreationService.createFunction(root);
        var source = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
        var target = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
        var plainSuccession = this.commonUpdateService.createFunctionalChainSuccession(chain, source, target);
        var condition = SysmlFactory.eINSTANCE.createAttributeUsage();
        new MetamodelMutationElementService().addChildInParent(chain, condition);
        var guard = SysmlFactory.eINSTANCE.createFeatureReferenceExpression();
        var reference = SysmlFactory.eINSTANCE.createMembership();
        reference.setMemberElement(condition);
        guard.getOwnedRelationship().add(reference);

        var firstTransition = this.commonUpdateService.createFunctionalChainGuardedSuccession(chain, source, target, guard);
        var secondGuard = SysmlFactory.eINSTANCE.createLiteralBoolean();
        var secondTransition = this.commonUpdateService.createFunctionalChainGuardedSuccession(chain, source, target, secondGuard);

        assertThat(chain.getOwnedFeature()).containsExactly(source, target, plainSuccession, condition, firstTransition, secondTransition);
        this.assertSuccession(plainSuccession, chain, source, target);
        assertThat(firstTransition.getGuardExpression()).containsExactly(guard);
        assertThat(secondTransition.getGuardExpression()).containsExactly(secondGuard);
        assertThat(secondTransition.getElementId()).isNotEqualTo(firstTransition.getElementId());
        assertThat(reference.getMemberElement()).isSameAs(condition);
        assertThat(condition.getOwner()).isSameAs(chain);
        assertThat(guard.getOwnedRelationship()).containsExactly(reference);
        assertThat(firstTransition.getSource()).isSameAs(source);
        assertThat(firstTransition.getTarget()).isSameAs(target);
    }

    private void assertSuccession(SuccessionAsUsage succession, ActionUsage chain, PerformActionUsage source, PerformActionUsage target) {
        assertThat(succession.getOwner()).isSameAs(chain);
        assertThat(succession.getElementId()).isNotBlank();
        assertThat(new MetamodelQueryElementService().getConnectorSource(succession)).isSameAs(source);
        assertThat(new MetamodelQueryElementService().getConnectorTarget(succession)).containsExactly(target);
        assertThat(source.getOwner()).isSameAs(chain);
        assertThat(target.getOwner()).isSameAs(chain);
    }

    @Test
    public void createFunctionalChainInvolvementFunctionShouldCreatePerformanceOfExistingFunction() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var function = this.commonCreationService.createFunction(root);
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(chain)).isEmpty();
        assertThat(chain.getOwnedFeature()).isEmpty();

        var performance = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);

        assertThat(performance.getOwner()).isSameAs(chain);
        assertThat(performance.getOwnedReferenceSubsetting().getReferencedFeature()).isSameAs(function);
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(chain)).containsExactly(performance);
        assertThat(this.commonQueryService.getInvolvedFunctions(chain)).containsExactly(function);
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(chain)).isEmpty();
        assertThat(function.getOwner()).isSameAs(root);
    }

    @Test
    public void createFunctionalChainInvolvementFunctionShouldRejectInvalidEndpoints() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        assertThat(this.commonCreationService.createFunctionalChainInvolvementFunction(root, root)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvementFunction(chain, chain)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvementFunction(null, root)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvementFunction(chain, null)).isNull();
        assertThat(chain.getOwnedFeature()).isEmpty();
    }

    @Test
    public void createFunctionalChainInvolvementLinkShouldPreserveExistingInvolvements() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var first = this.commonCreationService.createFunction(root);
        var second = this.commonCreationService.createFunction(root);
        var third = this.commonCreationService.createFunction(root);
        var firstExchange = this.commonCreationService.createFunctionalExchange(first, second);
        var secondExchange = this.commonCreationService.createFunctionalExchange(second, third);
        var chain = this.commonCreationService.createFunctionalChain(root, List.of(firstExchange));
        var retained = this.commonQueryService.getInvolvedFunctionPerformActions(chain);

        this.commonCreationService.createFunctionalChainInvolvementLink(chain, firstExchange);
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(chain)).containsExactlyElementsOf(retained);
        this.commonCreationService.createFunctionalChainInvolvementLink(chain, secondExchange);

        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(chain)).containsExactly(firstExchange, secondExchange);
        assertThat(this.commonQueryService.getInvolvedFunctions(chain)).containsExactlyInAnyOrder(first, second, third);
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(chain)).containsAll(retained).hasSize(3);
    }

    @Test
    public void createPackageShouldInitializeNamedPackagesUnderSelectedOwner() {
        var owner = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var first = this.commonCreationService.createPackage(owner);
        var second = this.commonCreationService.createPackage(owner);
        var nested = this.commonCreationService.createPackage(first);
        assertThat(first.getOwner()).isSameAs(owner);
        assertThat(second.getOwner()).isSameAs(owner);
        assertThat(nested.getOwner()).isSameAs(first);
        assertThat(first.getDeclaredName()).isEqualTo("Package 1");
        assertThat(second.getDeclaredName()).isEqualTo("Package 2");
        assertThat(first.getElementId()).isNotBlank();
        assertThat(nested.getElementId()).isNotBlank().isNotEqualTo(first.getElementId());
    }

    @Test
    public void createFunctionInPackageShouldKeepParentFunctionAllocation() {
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var component = this.commonCreationService.createComponent(structure);
        var parent = this.commonCreationService.createFunction(component);
        var pkg = this.commonCreationService.createPackage(parent);
        var child = this.commonCreationService.createFunction(pkg);
        assertThat(this.commonQueryService.getAllocatingComponent(child)).contains(component);
        assertThat(child.getOwner()).isSameAs(pkg);
    }

    @Test
    public void createFunctionalChainInStructurePackageShouldNotBeCreated() {
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var originalChildren = List.copyOf(structure.getOwnedRelationship());
        assertThat(this.commonCreationService.createFunctionalChain(structure, List.of())).isNull();
        assertThat(structure.getOwnedRelationship()).containsExactlyElementsOf(originalChildren);
    }

    @Test
    public void createPackageUnderFunctionShouldUseSelectedOwner() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        var pkg = this.commonCreationService.createPackage(root);

        assertThat(pkg.getOwner()).isSameAs(root);
        assertThat(pkg.getDeclaredName()).startsWith("Package");
    }

    @Test
    public void createFunctionInPackageShouldUseSelectedOwner() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var pkg = this.commonCreationService.createPackage(root);

        var function = this.commonCreationService.createFunction(pkg);

        assertThat(function.getOwner()).isSameAs(pkg);
        assertThat(this.commonQueryService.isFunction(function)).isTrue();
    }

    @Test
    public void createFunctionalChainWhenEmptyShouldUseSelectedFunctionContainer() {
        var functions = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage();
        var root = functions.getRootFunction().getElement();
        var pkg = this.commonCreationService.createPackage(root);

        for (var container : List.of(functions.getElement(), root, pkg)) {
            var chain = this.commonCreationService.createFunctionalChain(container, List.of());

            assertThat(chain.getOwner()).isSameAs(container);
            assertThat(this.commonQueryService.isFunctionalChain(chain)).isTrue();
            assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(chain)).isEmpty();
        }
    }

    @Test
    public void createFunctionalChainUnderCapabilityShouldUseSelectedCapabilityContainer() {
        for (var perspective : List.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())) {
            var capability = this.commonCreationService.createCapability(perspective.getCapabilitiesPackage().getElement());

            var chain = this.commonCreationService.createFunctionalChain(capability, List.of());

            assertThat(chain).isNotNull();
            assertThat(chain.getOwner()).isSameAs(capability);
            assertThat(this.commonQueryService.isFunctionalChain(chain)).isTrue();
            assertThat(chain.getDeclaredName()).isEqualTo("FunctionalChain 1");
            assertThat(chain.getElementId()).isNotBlank();
            assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(chain)).isEmpty();
        }
    }

    @Test
    public void createFunctionalChainInvolvementShouldCreateDistinctPerformancesOfExistingChain() {
        for (var perspective : List.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())) {
            var root = perspective.getFunctionsPackage().getRootFunction().getElement();
            var chain = this.commonCreationService.createFunctionalChain(root, List.of());
            var referencedChain = this.commonCreationService.createFunctionalChain(root, List.of());

            var performance = this.commonCreationService.createFunctionalChainInvolvement(chain, referencedChain);

            assertThat(performance).isNotNull();
            assertThat(performance.getOwner()).isSameAs(chain);
            assertThat(performance.getOwnedReferenceSubsetting().getReferencedFeature()).isSameAs(referencedChain);
            assertThat(this.commonQueryService.getPerformedAction(performance)).contains(referencedChain);
            assertThat(performance.getOwnedRelationship().stream()
                    .filter(Subsetting.class::isInstance)
                    .map(Subsetting.class::cast)
                    .map(Subsetting::getSubsettedFeature))
                    .anySatisfy(role -> assertThat(role.getQualifiedName()).isEqualTo("Arcadia::FunctionalChain::referencedFunctionalChains"));
            var secondPerformance = this.commonCreationService.createFunctionalChainInvolvement(chain, referencedChain);
            assertThat(secondPerformance).isNotNull().isNotSameAs(performance);
            assertThat(this.commonQueryService.getPerformedAction(secondPerformance)).contains(referencedChain);
            assertThat(chain.getOwnedFeature()).containsExactly(performance, secondPerformance);
            assertThat(referencedChain.getOwner()).isSameAs(root);
            assertThat(this.commonQueryService.getInvolvedFunctions(chain)).isEmpty();
            assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(chain)).isEmpty();
        }
    }

    @Test
    public void createFunctionalChainInvolvementShouldRejectInvalidEndpoints() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var originalRelationships = List.copyOf(chain.getOwnedRelationship());

        assertThat(this.commonCreationService.createFunctionalChainInvolvement(chain, root)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(root, chain)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(null, chain)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(chain, null)).isNull();
        assertThat(chain.getOwnedRelationship()).containsExactlyElementsOf(originalRelationships);
    }

    @Test
    public void createFunctionalChainInvolvementShouldRejectDirectAndIndirectCycles() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var first = this.commonCreationService.createFunctionalChain(root, List.of());
        var second = this.commonCreationService.createFunctionalChain(root, List.of());
        var third = this.commonCreationService.createFunctionalChain(root, List.of());
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(first, second)).isNotNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(second, third)).isNotNull();
        var originalRelationships = List.copyOf(third.getOwnedRelationship());

        assertThat(this.commonCreationService.createFunctionalChainInvolvement(third, third)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(second, first)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainInvolvement(third, first)).isNull();
        assertThat(third.getOwnedRelationship()).containsExactlyElementsOf(originalRelationships);
    }

    @Test
    public void createCapabilityInvolvementShouldSupportMissionsAndCapabilitiesWithoutDuplicates() {
        var context = this.capellaModel.getSystemAnalysisPerspective().getElement();
        var mission = this.commonCreationService.createMission(context);
        var capability = this.commonCreationService.createCapability(context);
        var actor = this.commonCreationService.createActor(context);

        this.commonCreationService.createCapabilityInvolvement(mission, actor);
        this.commonCreationService.createCapabilityInvolvement(capability, actor);
        this.commonCreationService.createCapabilityInvolvement(mission, actor);

        assertThat(this.commonQueryService.getInvolvedComponents(mission)).containsExactly(actor);
        assertThat(this.commonQueryService.getInvolvedComponents(capability)).containsExactly(actor);
    }

    @Test
    public void createMissionShouldCreateNamedMissionsInTheCapabilitiesPackage() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var capabilitiesPackage = perspective.getCapabilitiesPackage().getElement();

        var firstMission = this.commonCreationService.createMission(capabilitiesPackage);
        var secondMission = this.commonCreationService.createMission(perspective.getStructurePackage().getElement());

        assertThat(firstMission.getOwner()).isSameAs(capabilitiesPackage);
        assertThat(secondMission.getOwner()).isSameAs(capabilitiesPackage);
        assertThat(this.commonQueryService.getArcadiaType(firstMission)).contains("Arcadia::Mission");
        assertThat(firstMission.getDeclaredName()).isEqualTo("M 1");
        assertThat(secondMission.getDeclaredName()).isEqualTo("M 2");
    }

    @Test
    public void createMissionShouldKeepTheSelectedCapabilitiesSubPackage() {
        var capabilitiesPackage = this.capellaModel.getSystemAnalysisPerspective().getCapabilitiesPackage().getElement();
        var subPackage = SysmlFactory.eINSTANCE.createPackage();
        new MetamodelMutationElementService().addChildInParent(capabilitiesPackage, subPackage);

        var mission = this.commonCreationService.createMission(subPackage);

        assertThat(mission.getOwner()).isSameAs(subPackage);
        assertThat(mission.getDeclaredName()).isEqualTo("M 1");
        assertThat(this.commonQueryService.getArcadiaType(mission)).contains("Arcadia::Mission");
    }

    @Test
    public void createMissionShouldUseTheCapabilitiesPackageRegardlessOfPerspective() {
        var capabilitiesPackage = this.capellaModel.getOperationalAnalysisPerspective().getCapabilitiesPackage().getElement();

        var mission = this.commonCreationService.createMission(capabilitiesPackage);

        assertThat(mission.getOwner()).isSameAs(capabilitiesPackage);
        assertThat(this.commonQueryService.getArcadiaType(mission)).contains("Arcadia::Mission");
        assertThat(mission.getDeclaredName()).isEqualTo("M 1");
    }

    @Test
    public void createMissionShouldRejectDetachedContextsWithoutChangingThem() {
        var parent = SysmlFactory.eINSTANCE.createPackage();

        assertThat(this.commonCreationService.createMission(parent)).isNull();

        assertThat(parent.getOwnedElement()).isEmpty();
    }

    @Test
    public void createDescribesToArcadiaPortShouldBePossible() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var requirement = this.commonCreationService.createRequirement(perspective.getElement());
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var port = this.commonCreationService.createComponentPort(component, FeatureDirectionKind.IN);

        var describes = this.commonCreationService.createDescribes(requirement, port);

        assertThat(describes).isNotNull();
        assertThat(this.commonQueryService.isDescribes(describes)).isTrue();
        assertThat(this.commonQueryService.getDescribesSource(describes)).isSameAs(requirement);
        assertThat(this.commonQueryService.getDescribesTarget(describes)).isSameAs(port);
    }

    @Test
    public void createComponentShouldCreateNonActorComponentInParent() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component = this.commonCreationService.createComponent(parent);
        assertThat(parent.getOwnedElement()).contains(component);
        assertThat(this.commonQueryService.isComponent(component)).isTrue();
        assertThat(this.commonQueryService.isComponentActor(component)).isFalse();
    }

    @Test
    public void createActorShouldCreateActorComponentInParent() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage actor = this.commonCreationService.createActor(parent);
        assertThat(parent.getOwnedElement()).contains(actor);
        assertThat(this.commonQueryService.isComponent(actor)).isTrue();
        assertThat(this.commonQueryService.isComponentActor(actor)).isTrue();
    }

    @Test
    public void createFunctionWhenParentIsNotAFunctionShouldCreateItInTheRootFunctionOfEachArchitecture() {
        ActionUsage function1 = this.commonCreationService.createFunction(this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement());
        assertThat(function1.getOwner()).isEqualTo(this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement());

        ActionUsage function2 = this.commonCreationService.createFunction(this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement());
        assertThat(function2.getOwner()).isEqualTo(this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement());

        ActionUsage function3 = this.commonCreationService.createFunction(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        assertThat(function3.getOwner()).isEqualTo(this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement());
    }

    @Test
    public void createFunctionWhenParentIsFunctionShouldCreateTheFunctionInParentFunction() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);

        assertThat(rootFunction.getOwnedElement()).contains(function1);

        ActionUsage function2 = this.commonCreationService.createFunction(function1);
        assertThat(function1.getOwnedElement()).contains(function2);
    }

    @Test
    public void createFunctionWhenParentIsComponentShouldAllocateTheFunctionToTheComponent() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component = this.commonCreationService.createComponent(structurePackage);
        ActionUsage function = this.commonCreationService.createFunction(component);

        assertThat(this.commonQueryService.getAllocatingComponent(function))
                .isPresent()
                .get()
                .isEqualTo(component);
        assertThat(this.commonQueryService.getAllocatedFunctions(component)).contains(function);
    }

    @Test
    public void createFunctionWhenParentIsAllocatedFunctionShouldAllocateTheFunctionToItsParentAllocatingComponent() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component = this.commonCreationService.createComponent(structurePackage);
        ActionUsage function1 = this.commonCreationService.createFunction(component);
        ActionUsage function2 = this.commonCreationService.createFunction(function1);

        assertThat(this.commonQueryService.getAllocatingComponent(function2))
                .isPresent()
                .get()
                .isEqualTo(component);
        assertThat(this.commonQueryService.getAllocatedFunctions(component)).contains(function1, function2);
    }

    @Test
    public void createFunctionPortShouldSetPortDirectionAndName() {
        ActionUsage function = this.commonCreationService.createFunction(this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement());

        ItemUsage inPort = this.commonCreationService.createFunctionPort(function, FeatureDirectionKind.IN);
        assertThat(inPort.getDirection()).isEqualTo(FeatureDirectionKind.IN);
        assertThat(inPort.getDeclaredName()).startsWith("FIP ");

        ItemUsage outPort = this.commonCreationService.createFunctionPort(function, FeatureDirectionKind.OUT);
        assertThat(outPort.getDirection()).isEqualTo(FeatureDirectionKind.OUT);
        assertThat(outPort.getDeclaredName()).startsWith("FOP ");

        ItemUsage inOutPort = this.commonCreationService.createFunctionPort(function, FeatureDirectionKind.INOUT);
        assertThat(inOutPort.getDirection()).isEqualTo(FeatureDirectionKind.INOUT);
        assertThat(inOutPort.getDeclaredName()).startsWith("FP ");
    }

    @Test
    public void createComponentExchangeWhenEndpointsAreComponentsShouldCreateAndConnectPorts() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PartUsage component2 = this.commonCreationService.createComponent(parent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);

        assertThat(this.commonQueryService.getComponentExchangeSource(componentExchange))
                .matches(this.commonQueryService::isComponentPort)
                .matches(sourcePort -> Objects.equals(sourcePort.getDirection(), FeatureDirectionKind.OUT))
                .matches(sourcePort -> Objects.equals(sourcePort.getOwner(), component1));

        assertThat(this.commonQueryService.getComponentExchangeTarget(componentExchange))
                .matches(this.commonQueryService::isComponentPort)
                .matches(targetPort -> Objects.equals(targetPort.getDirection(), FeatureDirectionKind.IN))
                .matches(targetPort -> Objects.equals(targetPort.getOwner(), component2));

        assertThat(componentExchange.getOwner()).isEqualTo(parent);
    }

    @Test
    public void createComponentExchangeWhenEndpointsAreSubComponentsShouldCreateExchangeInParentComponent() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage parentComponent = this.commonCreationService.createComponent(parent);
        PartUsage component1 = this.commonCreationService.createComponent(parentComponent);
        PartUsage component2 = this.commonCreationService.createComponent(parentComponent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);

        assertThat(componentExchange.getOwner()).isEqualTo(parentComponent);
    }

    @Test
    public void createComponentExchangeWhenEndpointsArePortsShouldConnectTheProvidedPorts() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PortUsage port1 = this.commonCreationService.createComponentPort(component1, FeatureDirectionKind.OUT);
        PartUsage component2 = this.commonCreationService.createComponent(parent);
        PortUsage port2 = this.commonCreationService.createComponentPort(component2, FeatureDirectionKind.IN);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(port1, port2);

        assertThat(this.commonQueryService.getComponentExchangeSource(componentExchange)).isEqualTo(port1);
        assertThat(this.commonQueryService.getComponentExchangeTarget(componentExchange)).isEqualTo(port2);
        assertThat(componentExchange.getOwner()).isEqualTo(parent);
    }

    @Test
    public void createComponentExchangeWhenEndpointsArePortsOfSubComponentsShouldCreateExchangeInParentComponent() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage parentComponent = this.commonCreationService.createComponent(parent);
        PartUsage component1 = this.commonCreationService.createComponent(parentComponent);
        PortUsage port1 = this.commonCreationService.createComponentPort(component1, FeatureDirectionKind.OUT);
        PartUsage component2 = this.commonCreationService.createComponent(parentComponent);
        PortUsage port2 = this.commonCreationService.createComponentPort(component2, FeatureDirectionKind.IN);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(port1, port2);

        assertThat(componentExchange.getOwner()).isEqualTo(parentComponent);
    }

    @Test
    public void createComponentExchangeWhenEndpointsAreTheSameComponentShouldCreateExchangeAndPorts() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component1);

        assertThat(componentExchange).isNotNull();
        var sourcePort = this.commonQueryService.getComponentExchangeSource(componentExchange);
        var targetPort = this.commonQueryService.getComponentExchangeTarget(componentExchange);
        assertThat(sourcePort.getDirection()).isEqualTo(FeatureDirectionKind.OUT);
        assertThat(targetPort.getDirection()).isEqualTo(FeatureDirectionKind.IN);
        assertThat(sourcePort).isNotEqualTo(targetPort);
        assertThat(component1.getNestedPort()).containsExactlyInAnyOrder(sourcePort, targetPort);
    }

    @Test
    public void createComponentExchangeWhenEndpointPortsBelongToSameComponentShouldConnectProvidedPorts() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PortUsage port1 = this.commonCreationService.createComponentPort(component1, FeatureDirectionKind.OUT);
        PortUsage port2 = this.commonCreationService.createComponentPort(component1, FeatureDirectionKind.IN);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(port1, port2);

        assertThat(componentExchange).isNotNull();
        assertThat(this.commonQueryService.getComponentExchangeSource(componentExchange)).isEqualTo(port1);
        assertThat(this.commonQueryService.getComponentExchangeTarget(componentExchange)).isEqualTo(port2);
        assertThat(component1.getNestedPort()).containsExactlyInAnyOrder(port1, port2);
    }

    @Test
    public void createComponentExchangeWhenComponentsBelongToDifferentStructurePackagesShouldNotCreateComponentExchangeAndPorts() {
        Package logicalArchitectureStructurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(logicalArchitectureStructurePackage);
        Package systemAnalysisStructurePackage = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        PartUsage component2 = this.commonCreationService.createComponent(systemAnalysisStructurePackage);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);

        assertThat(componentExchange).isNull();
        assertThat(component1.getNestedPort()).isEmpty();
        assertThat(component2.getNestedPort()).isEmpty();
    }

    @Test
    public void createFunctionalExchangeWhenEndpointsAreFunctionsShouldCreateAndConnectPorts() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function2);

        assertThat(this.commonQueryService.getFunctionalExchangeSource(functionalExchange))
                .matches(this.commonQueryService::isFunctionPort)
                .matches(sourcePort -> Objects.equals(((ItemUsage) sourcePort).getDirection(), FeatureDirectionKind.OUT))
                .matches(sourcePort -> Objects.equals(sourcePort.getOwner(), function1));

        assertThat(this.commonQueryService.getFunctionalExchangeTarget(functionalExchange))
                .matches(this.commonQueryService::isFunctionPort)
                .matches(targetPort -> Objects.equals(((ItemUsage) targetPort).getDirection(), FeatureDirectionKind.IN))
                .matches(targetPort -> Objects.equals(targetPort.getOwner(), function2));

        assertThat(functionalExchange.getOwner()).isEqualTo(rootFunction);
    }

    @Test
    public void createFunctionalExchangeWhenEndpointsAreSubFunctionsShouldCreateFunctionalExchangeInCommonAncestor() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function11 = this.commonCreationService.createFunction(function1);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function21 = this.commonCreationService.createFunction(function2);
        ActionUsage function211 = this.commonCreationService.createFunction(function21);
        FlowUsage functionalExchange1 = this.commonCreationService.createFunctionalExchange(function11, function211);
        assertThat(functionalExchange1.getOwner()).isEqualTo(rootFunction);

        ActionUsage function212 = this.commonCreationService.createFunction(function21);
        FlowUsage functionalExchange2 = this.commonCreationService.createFunctionalExchange(function211, function212);
        assertThat(functionalExchange2.getOwner()).isEqualTo(function21);
    }

    @Test
    public void createFunctionalExchangeWhenEndpointsArePortsShouldConnectTheProvidedPorts() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ItemUsage port1 = this.commonCreationService.createFunctionPort(function1, FeatureDirectionKind.OUT);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        ItemUsage port2 = this.commonCreationService.createFunctionPort(function2, FeatureDirectionKind.IN);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(port1, port2);

        assertThat(this.commonQueryService.getFunctionalExchangeSource(functionalExchange)).isEqualTo(port1);
        assertThat(this.commonQueryService.getFunctionalExchangeTarget(functionalExchange)).isEqualTo(port2);
        assertThat(functionalExchange.getOwner()).isEqualTo(rootFunction);
    }

    @Test
    public void createFunctionalExchangeWhenEndpointsAreTheSameFunctionShouldCreateExchangeAndPorts() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function1);

        assertThat(functionalExchange).isNotNull();
        var sourcePort = (ItemUsage) this.commonQueryService.getFunctionalExchangeSource(functionalExchange);
        var targetPort = (ItemUsage) this.commonQueryService.getFunctionalExchangeTarget(functionalExchange);
        assertThat(sourcePort.getDirection()).isEqualTo(FeatureDirectionKind.OUT);
        assertThat(targetPort.getDirection()).isEqualTo(FeatureDirectionKind.IN);
        assertThat(sourcePort).isNotEqualTo(targetPort);
        assertThat(function1.getNestedItem()).containsExactlyInAnyOrder(sourcePort, targetPort);
    }

    @Test
    public void createFunctionalExchangeWhenEndpointPortsBelongToSameFunctionShouldConnectProvidedPorts() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ItemUsage port1 = this.commonCreationService.createFunctionPort(function1, FeatureDirectionKind.OUT);
        ItemUsage port2 = this.commonCreationService.createFunctionPort(function1, FeatureDirectionKind.IN);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(port1, port2);

        assertThat(functionalExchange).isNotNull();
        assertThat(this.commonQueryService.getFunctionalExchangeSource(functionalExchange)).isEqualTo(port1);
        assertThat(this.commonQueryService.getFunctionalExchangeTarget(functionalExchange)).isEqualTo(port2);
        assertThat(function1.getNestedItem()).containsExactlyInAnyOrder(port1, port2);
    }

    @Test
    public void createFunctionalExchangeWhenFunctionsBelongToDifferentFunctionsPackagesShouldNotCreateFunctionalExchangeAndPorts() {
        ActionUsage logicalArchitectureRootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(logicalArchitectureRootFunction);
        ActionUsage systemAnalysisRootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function2 = this.commonCreationService.createFunction(systemAnalysisRootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function2);

        assertThat(functionalExchange).isNull();
        assertThat(function1.getNestedItem()).isEmpty();
        assertThat(function2.getNestedItem()).isEmpty();
    }

    @Test
    public void createFunctionalChainOnFunctionalExchangesShouldCreateAFunctionalChainWithExchangesInTheProvidedOrder() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange1 = this.commonCreationService.createFunctionalExchange(function1, function2);

        ActionUsage function3 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange2 = this.commonCreationService.createFunctionalExchange(function2, function3);

        // functional exchange not involved in the chain.
        FlowUsage functionalExchange3 = this.commonCreationService.createFunctionalExchange(function3, function2);

        // Functional chains are usually created on the diagram background, so the first argument is the diagram's semantic element: the structure package.
        ActionUsage functionalChain = this.commonCreationService.createFunctionalChain(structurePackage, List.of(functionalExchange1, functionalExchange2));

        assertThat(this.commonQueryService.isFunctionalChain(functionalChain)).isTrue();
        assertThat(rootFunction.getOwnedElement()).contains(functionalChain);
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain)).containsExactly(functionalExchange1, functionalExchange2);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange1)).containsExactly(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange2)).containsExactly(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function1)).contains(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function2)).contains(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function3)).contains(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange3)).isEmpty();
    }

    @Test
    public void createFunctionalChainOnFunctionalExchangesInSubFunctionsShouldCreateAFunctionalChainInTheAppropriateParent() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        ActionUsage subFunction1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage subFunction11 = this.commonCreationService.createFunction(subFunction1);
        ActionUsage subFunction12 = this.commonCreationService.createFunction(subFunction1);
        FlowUsage functionalExchange11 = this.commonCreationService.createFunctionalExchange(subFunction11, subFunction12);
        assertThat(functionalExchange11.getOwner()).isEqualTo(subFunction1);

        ActionUsage subFunction13 = this.commonCreationService.createFunction(subFunction1);
        FlowUsage functionalExchange12 = this.commonCreationService.createFunctionalExchange(subFunction12, subFunction13);
        assertThat(functionalExchange12.getOwner()).isEqualTo(subFunction1);

        ActionUsage functionalChain1 = this.commonCreationService.createFunctionalChain(structurePackage, List.of(functionalExchange11, functionalExchange12));
        assertThat(functionalChain1.getOwner()).isEqualTo(subFunction1);

        ActionUsage subFunction2 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage subFunction21 = this.commonCreationService.createFunction(subFunction2);
        ActionUsage subFunction22 = this.commonCreationService.createFunction(subFunction2);
        FlowUsage functionalExchange21 = this.commonCreationService.createFunctionalExchange(subFunction21, subFunction22);
        assertThat(functionalExchange21.getOwner()).isEqualTo(subFunction2);

        ActionUsage functionalChain2 = this.commonCreationService.createFunctionalChain(structurePackage, List.of(functionalExchange11, functionalExchange12, functionalExchange21));
        assertThat(functionalChain2.getOwner()).isEqualTo(rootFunction);
    }

    @Test
    public void setCapabilityGeneralisationSourceShouldRejectComponentsWithoutModifyingTheGeneralization() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var sourceCapability = this.commonCreationService.createCapability(perspective.getElement());
        var targetCapability = this.commonCreationService.createCapability(perspective.getElement());
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        this.commonCreationService.createCapabilityGeneralization(sourceCapability, targetCapability);
        var generalization = sourceCapability.getOwnedRelationship().stream()
                .filter(Subsetting.class::isInstance)
                .map(Subsetting.class::cast)
                .findFirst()
                .orElseThrow();

        var sourceResult = this.commonUpdateService.setCapabilityGeneralisationSource(generalization, sourceCapability, component);

        assertThat(sourceResult).isSameAs(sourceCapability);
        assertThat(generalization.getSubsettingFeature()).isSameAs(sourceCapability);
        assertThat(generalization.getSubsettedFeature()).isSameAs(targetCapability);
    }

    @Test
    public void setCapabilityGeneralisationTargetShouldRejectComponentsWithoutModifyingTheGeneralization() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var sourceCapability = this.commonCreationService.createCapability(perspective.getElement());
        var targetCapability = this.commonCreationService.createCapability(perspective.getElement());
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        this.commonCreationService.createCapabilityGeneralization(sourceCapability, targetCapability);
        var generalization = sourceCapability.getOwnedRelationship().stream()
                .filter(Subsetting.class::isInstance)
                .map(Subsetting.class::cast)
                .findFirst()
                .orElseThrow();

        var targetResult = this.commonUpdateService.setCapabilityGeneralisationTarget(generalization, targetCapability, component);

        assertThat(targetResult).isSameAs(targetCapability);
        assertThat(generalization.getSubsettingFeature()).isSameAs(sourceCapability);
        assertThat(generalization.getSubsettedFeature()).isSameAs(targetCapability);
    }

    @Test
    public void createFunctionalChainExchangeContextShouldOwnTheExpressionAndPreserveReferencesInEveryPerspective() {
        Stream.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())
                .forEach(perspective -> {
                    var root = perspective.getFunctionsPackage().getRootFunction().getElement();
                    var chain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var link = SysmlFactory.eINSTANCE.createFlowUsage();
                    new MetamodelMutationElementService().addChildInParent(chain, link);
                    var condition = SysmlFactory.eINSTANCE.createAttributeUsage();
                    new MetamodelMutationElementService().addChildInParent(chain, condition);
                    var expression = SysmlFactory.eINSTANCE.createFeatureReferenceExpression();
                    var reference = SysmlFactory.eINSTANCE.createMembership();
                    reference.setMemberElement(condition);
                    expression.getOwnedRelationship().add(reference);

                    var context = this.commonCreationService.createFunctionalChainExchangeContext(link, "exchange context", expression);
                    var secondContext = this.commonCreationService.createFunctionalChainExchangeContext(link, "other context", SysmlFactory.eINSTANCE.createLiteralBoolean());

                    assertThat(context.getOwner()).isSameAs(link);
                    assertThat(context.getDeclaredName()).isEqualTo("exchange context");
                    assertThat(context.getElementId()).isNotBlank().isNotEqualTo(secondContext.getElementId());
                    assertThat(new MetamodelQueryElementService().getResultExpressionMembership(context).getOwnedResultExpression()).isSameAs(expression);
                    assertThat(expression.getOwner()).isSameAs(context);
                    assertThat(reference.getMemberElement()).isSameAs(condition);
                    assertThat(condition.getOwner()).isSameAs(chain);
                    assertThat(link.getOwnedFeature()).containsExactly(context, secondContext);
                });
    }

    @Test
    public void createFunctionalChainBindingShouldBindTwoFunctionInvolvementsInEveryPerspective() {
        Stream.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())
                .forEach(perspective -> {
                    var root = perspective.getFunctionsPackage().getRootFunction().getElement();
                    var chain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var function = this.commonCreationService.createFunction(root);
                    var source = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
                    var target = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);

                    var binding = this.commonCreationService.createFunctionalChainBinding(chain, source, target, null, null);

                    assertThat(binding.getOwner()).isSameAs(chain);
                    assertThat(binding.getElementId()).isNotBlank();
                    assertThat(binding.getConnectorEnd()).hasSize(2);
                    assertThat(binding.getConnectorEnd().getFirst().getOwnedReferenceSubsetting().getReferencedFeature()).isSameAs(source);
                    assertThat(binding.getConnectorEnd().getLast().getOwnedReferenceSubsetting().getReferencedFeature()).isSameAs(target);
                    assertThat(chain.getOwnedFeature()).containsExactly(source, target, binding);
                    assertThat(source.getOwner()).isSameAs(chain);
                    assertThat(target.getOwner()).isSameAs(chain);
                    assertThat(function.getOwner()).isSameAs(root);
                });
    }

    @Test
    public void createFunctionalChainBindingWhenInvolvementsBelongToDifferentChainsShouldUseTheReferencingChainInEveryPerspective() {
        Stream.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective())
                .forEach(perspective -> {
                    var root = perspective.getFunctionsPackage().getRootFunction().getElement();
                    var sourceChain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var targetChain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var function = this.commonCreationService.createFunction(root);
                    var source = this.commonCreationService.createFunctionalChainInvolvementFunction(sourceChain, function);
                    var target = this.commonCreationService.createFunctionalChainInvolvementFunction(targetChain, function);
                    var compositeChain = this.commonCreationService.createFunctionalChain(root, List.of());
                    var sourceReference = this.commonCreationService.createFunctionalChainInvolvement(compositeChain, sourceChain);
                    var targetReference = this.commonCreationService.createFunctionalChainInvolvement(compositeChain, targetChain);

                    assertThat(this.commonCreationService.createFunctionalChainBinding(compositeChain, source, target, null, targetReference)).isNull();
                    assertThat(this.commonCreationService.createFunctionalChainBinding(compositeChain, source, target, sourceReference, null)).isNull();
                    assertThat(this.commonCreationService.createFunctionalChainBinding(compositeChain, source, target, targetReference, sourceReference)).isNull();

                    var binding = this.commonCreationService.createFunctionalChainBinding(compositeChain, source, target, sourceReference, targetReference);

                    assertThat(binding.getOwner()).isSameAs(compositeChain);
                    assertThat(binding.getElementId()).isNotBlank();
                    assertThat(binding.getConnectorEnd()).hasSize(2);
                    var sourcePath = binding.getConnectorEnd().getFirst().getOwnedReferenceSubsetting().getReferencedFeature();
                    var targetPath = binding.getConnectorEnd().getLast().getOwnedReferenceSubsetting().getReferencedFeature();
                    assertThat(sourcePath.getOwnedFeatureChaining()).extracting(FeatureChaining::getChainingFeature).containsExactly(sourceReference, source);
                    assertThat(targetPath.getOwnedFeatureChaining()).extracting(FeatureChaining::getChainingFeature).containsExactly(targetReference, target);
                    assertThat(compositeChain.getOwnedFeature()).containsExactly(sourceReference, targetReference, binding);
                    assertThat(root.getOwnedFeature()).doesNotContain(binding);
                    assertThat(sourceChain.getOwnedFeature()).containsExactly(source);
                    assertThat(targetChain.getOwnedFeature()).containsExactly(target);
                    assertThat(function.getOwner()).isSameAs(root);
                });
    }

    @Test
    public void createFunctionalChainBindingWhenChainsAreReferencedSeveralTimesShouldUseTheSuppliedReferences() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var sourceChain = this.commonCreationService.createFunctionalChain(root, List.of());
        var targetChain = this.commonCreationService.createFunctionalChain(root, List.of());
        var function = this.commonCreationService.createFunction(root);
        var source = this.commonCreationService.createFunctionalChainInvolvementFunction(sourceChain, function);
        var target = this.commonCreationService.createFunctionalChainInvolvementFunction(targetChain, function);
        var firstComposite = this.commonCreationService.createFunctionalChain(root, List.of());
        var firstSource = this.commonCreationService.createFunctionalChainInvolvement(firstComposite, sourceChain);
        var firstTarget = this.commonCreationService.createFunctionalChainInvolvement(firstComposite, targetChain);
        var secondComposite = this.commonCreationService.createFunctionalChain(root, List.of());
        var unselectedSource = this.commonCreationService.createFunctionalChainInvolvement(secondComposite, sourceChain);
        var unselectedTarget = this.commonCreationService.createFunctionalChainInvolvement(secondComposite, targetChain);
        var secondSource = this.commonCreationService.createFunctionalChainInvolvement(secondComposite, sourceChain);
        var secondTarget = this.commonCreationService.createFunctionalChainInvolvement(secondComposite, targetChain);

        assertThat(this.commonCreationService.createFunctionalChainBinding(secondComposite, source, target, firstSource, firstTarget)).isNull();
        var binding = this.commonCreationService.createFunctionalChainBinding(secondComposite, source, target, secondSource, secondTarget);

        assertThat(binding.getOwner()).isSameAs(secondComposite);
        assertThat(firstComposite.getOwnedFeature()).containsExactly(firstSource, firstTarget);
        assertThat(secondComposite.getOwnedFeature()).containsExactly(unselectedSource, unselectedTarget, secondSource, secondTarget, binding);
        var sourcePath = binding.getConnectorEnd().getFirst().getOwnedReferenceSubsetting().getReferencedFeature();
        var targetPath = binding.getConnectorEnd().getLast().getOwnedReferenceSubsetting().getReferencedFeature();
        assertThat(sourcePath.getOwnedFeatureChaining()).extracting(FeatureChaining::getChainingFeature).containsExactly(secondSource, source);
        assertThat(targetPath.getOwnedFeatureChaining()).extracting(FeatureChaining::getChainingFeature).containsExactly(secondTarget, target);
    }

    @Test
    public void createFunctionalChainExchangeContextWhenInputsAreInvalidShouldLeaveTheModelUnchanged() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var link = SysmlFactory.eINSTANCE.createFlowUsage();
        new MetamodelMutationElementService().addChildInParent(chain, link);
        var expression = SysmlFactory.eINSTANCE.createLiteralBoolean();

        assertThat(this.commonCreationService.createFunctionalChainExchangeContext(null, "context", expression)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainExchangeContext(SysmlFactory.eINSTANCE.createFlowUsage(), "context", expression)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainExchangeContext(link, "context", null)).isNull();
        assertThat(chain.getOwnedFeature()).containsExactly(link);
        assertThat(link.getOwnedFeature()).isEmpty();
        assertThat(expression.getOwner()).isNull();
    }

    @Test
    public void createFunctionalChainBindingWhenInputsAreInvalidShouldLeaveTheModelUnchanged() {
        var root = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var chain = this.commonCreationService.createFunctionalChain(root, List.of());
        var function = this.commonCreationService.createFunction(root);
        var source = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, function);
        var differentFunction = this.commonCreationService.createFunctionalChainInvolvementFunction(chain, this.commonCreationService.createFunction(root));
        var unrelatedChain = this.commonCreationService.createFunctionalChain(root, List.of());

        assertThat(this.commonCreationService.createFunctionalChainBinding(null, source, source, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(root, source, source, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(unrelatedChain, source, source, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(chain, source, differentFunction, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(chain, null, source, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(chain, source, null, null, null)).isNull();
        assertThat(this.commonCreationService.createFunctionalChainBinding(chain, SysmlFactory.eINSTANCE.createPerformActionUsage(), source, null, null)).isNull();
        assertThat(chain.getOwnedFeature()).containsExactly(source, differentFunction);
        assertThat(unrelatedChain.getOwnedFeature()).isEmpty();
    }

}
