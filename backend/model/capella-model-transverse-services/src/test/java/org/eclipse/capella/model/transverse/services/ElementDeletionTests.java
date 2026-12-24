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

import org.eclipse.capella.tests.fixtures.FunctionsPackage;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;
import org.junit.jupiter.api.Test;

/**
 * Tests the deletion of semantic elements.
 *
 * @author gdaniel
 */
public class ElementDeletionTests extends org.eclipse.capella.tests.semantic.AbstractSemanticTests {

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonUpdateService commonUpdateService = new CommonUpdateService();

    private final CommonDeletionService commonDeletionService = new CommonDeletionService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    @Test
    public void deleteRequirementShouldRemoveOnlyDependentSatisfactions() {
        var context = this.capellaModel.getSystemAnalysisPerspective().getElement();
        var component = this.commonCreationService.createActor(context);
        var requirement = this.commonCreationService.createRequirement(context);
        var other = this.commonCreationService.createRequirement(context);
        var link = this.commonCreationService.createDescribes(requirement, component);
        var membership = link.getOwningRelationship();
        var preserved = this.commonCreationService.createDescribes(other, component);

        this.commonDeletionService.delete(requirement);

        assertThat(component.getOwnedRelationship()).doesNotContain(membership);
        assertThat(component.getOwnedElement()).contains(preserved).doesNotContain(link);
        assertThat(preserved.getSatisfiedRequirement()).isSameAs(other);
        assertThat(component.eResource()).isNotNull();
    }

    @Test
    public void deleteCapabilityInvolvementShouldPreserveOtherActorsAndRemoveEmptyReference() {
        var context = this.capellaModel.getSystemAnalysisPerspective().getElement();
        var mission = this.commonCreationService.createMission(context);
        var first = this.commonCreationService.createActor(context);
        var second = this.commonCreationService.createActor(context);
        this.commonCreationService.createCapabilityInvolvement(mission, first);
        this.commonCreationService.createCapabilityInvolvement(mission, second);

        this.commonDeletionService.deleteCapabilityInvolvement(mission, first);
        assertThat(this.commonQueryService.getInvolvedComponents(mission)).containsExactly(second);
        this.commonDeletionService.deleteCapabilityInvolvement(mission, second);
        assertThat(this.commonQueryService.getInvolvedComponents(mission)).isEmpty();
        assertThat(mission.getNestedReference()).isEmpty();
    }

    @Test
    public void deleteRealizedFunctionShouldPreserveOtherRealizations() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var firstRealized = this.commonCreationService.createFunction(systemFunction);
        var secondRealized = this.commonCreationService.createFunction(systemFunction);
        this.commonUpdateService.setRealized(realizer, List.of(firstRealized, secondRealized));

        this.commonDeletionService.delete(firstRealized);

        assertThat(this.commonQueryService.getRealized(realizer)).containsExactly(secondRealized);
        assertThat(this.commonQueryService.getRealizing(secondRealized)).containsExactly(realizer);
    }

    @Test
    public void deleteLastRealizedFunctionShouldRemoveRealization() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.commonCreationService.createFunction(systemFunction);
        this.commonUpdateService.setRealized(realizer, realized);

        this.commonDeletionService.delete(realized);

        assertThat(this.commonQueryService.getRealizations(realizer)).isEmpty();
        assertThat(this.commonQueryService.getRealized(realizer)).isEmpty();
    }

    @Test
    public void deleteRealizingFunctionShouldPreserveOtherRealizers() {
        var logicalFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var firstRealizer = this.commonCreationService.createFunction(logicalFunction);
        var secondRealizer = this.commonCreationService.createFunction(logicalFunction);
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        this.commonUpdateService.setRealized(firstRealizer, realized);
        this.commonUpdateService.setRealized(secondRealizer, realized);

        this.commonDeletionService.delete(firstRealizer);

        assertThat(this.commonQueryService.getRealizing(realized)).containsExactly(secondRealizer);
        assertThat(this.commonQueryService.getRealized(secondRealizer)).containsExactly(realized);
    }

    @Test
    public void deleteFunctionContainingRealizedFunctionShouldRemoveDescendantRealization() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var parent = this.commonCreationService.createFunction(systemFunction);
        var realized = this.commonCreationService.createFunction(parent);
        var remaining = this.commonCreationService.createFunction(systemFunction);
        this.commonUpdateService.setRealized(realizer, List.of(realized, remaining));

        this.commonDeletionService.delete(parent);

        assertThat(this.commonQueryService.getRealized(realizer)).containsExactly(remaining);
        assertThat(this.commonQueryService.getRealizing(remaining)).containsExactly(realizer);
    }

    @Test
    public void deleteComponentExchangeSourcePortShouldDeleteComponentExchange() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PartUsage component2 = this.commonCreationService.createComponent(parent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);
        PortUsage sourcePort = this.commonQueryService.getComponentExchangeSource(componentExchange);
        assertThat(this.commonQueryService.isComponentPort(sourcePort)).isTrue();
        assertThat(parent.getOwnedElement()).contains(componentExchange);

        this.commonDeletionService.delete(sourcePort);
        assertThat(parent.getOwnedElement()).doesNotContain(componentExchange);
    }

    @Test
    public void deleteComponentExchangeTargetPortShouldDeleteComponentExchange() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PartUsage component2 = this.commonCreationService.createComponent(parent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);
        PortUsage targetPort = this.commonQueryService.getComponentExchangeTarget(componentExchange);
        assertThat(this.commonQueryService.isComponentPort(targetPort)).isTrue();
        assertThat(parent.getOwnedElement()).contains(componentExchange);

        this.commonDeletionService.delete(targetPort);
        assertThat(parent.getOwnedElement()).doesNotContain(componentExchange);
    }

    @Test
    public void deleteComponentExchangeShouldNotDeleteConnectedComponents() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage component1 = this.commonCreationService.createComponent(parent);
        PartUsage component2 = this.commonCreationService.createComponent(parent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);

        this.commonDeletionService.delete(componentExchange);
        assertThat(this.commonQueryService.getComponents(parent)).contains(component1, component2);
        assertThat(parent.getOwnedElement())
                .contains(component1, component2)
                .doesNotContain(componentExchange);
    }

    @Test
    public void deleteCapabilityInvolvementShouldRemoveTheLastInvolvedComponentReference() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var capability = this.commonCreationService.createCapability(perspective.getElement());
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        this.commonCreationService.createCapabilityInvolvement(capability, component);

        var result = this.commonDeletionService.deleteCapabilityInvolvement(capability, component);

        assertThat(result).isSameAs(capability);
        assertThat(this.commonQueryService.getInvolvedComponents(capability)).isEmpty();
    }

    @Test
    public void deleteComponentExchangeBetweenSubComponentsShouldRemoveTheComponentExchangeFromTheParentComponent() {
        Package parent = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage parentComponent = this.commonCreationService.createComponent(parent);
        PartUsage component1 = this.commonCreationService.createComponent(parentComponent);
        PartUsage component2 = this.commonCreationService.createComponent(parentComponent);
        InterfaceUsage componentExchange = this.commonCreationService.createComponentExchange(component1, component2);
        assertThat(parentComponent.getOwnedElement()).contains(componentExchange);

        this.commonDeletionService.delete(componentExchange);
        assertThat(parentComponent.getOwnedElement()).doesNotContain(componentExchange);
    }

    @Test
    public void deleteFunctionalExchangeSourcePortShouldDeleteFunctionalExchange() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function2);
        Element sourcePort = this.commonQueryService.getFunctionalExchangeSource(functionalExchange);
        assertThat(this.commonQueryService.isFunctionPort(sourcePort)).isTrue();
        assertThat(rootFunction.getOwnedElement()).contains(functionalExchange);

        this.commonDeletionService.delete(sourcePort);
        assertThat(rootFunction.getOwnedElement()).doesNotContain(functionalExchange);
    }

    @Test
    public void deleteFunctionalExchangeTargetPortShouldDeleteFunctionalExchange() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function2);
        Element targetPort = this.commonQueryService.getFunctionalExchangeTarget(functionalExchange);
        assertThat(this.commonQueryService.isFunctionPort(targetPort)).isTrue();
        assertThat(rootFunction.getOwnedElement()).contains(functionalExchange);

        this.commonDeletionService.delete(targetPort);
        assertThat(rootFunction.getOwnedElement()).doesNotContain(functionalExchange);
    }

    @Test
    public void deleteFunctionalExchangeShouldNotDeleteConnectedFunctions() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(function1, function2);

        this.commonDeletionService.delete(functionalExchange);
        assertThat(this.commonQueryService.getFunctions(rootFunction)).contains(function1, function2);
        assertThat(rootFunction.getOwnedElement()).contains(function1, function2);
        assertThat(rootFunction.getOwnedElement()).doesNotContain(functionalExchange);
    }

    @Test
    public void deleteFunctionShouldRemoveItsPerformActionsFromFunctionalChains() {
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        ActionUsage function = this.commonCreationService.createFunction(rootFunction);
        ActionUsage remainingFunction = this.commonCreationService.createFunction(rootFunction);
        ActionUsage firstChain = this.commonCreationService.createFunctionalChain(rootFunction, List.of());
        ActionUsage secondChain = this.commonCreationService.createFunctionalChain(rootFunction, List.of());
        var firstPerformance = this.commonCreationService.createFunctionalChainInvolvementFunction(firstChain, function);
        var secondPerformance = this.commonCreationService.createFunctionalChainInvolvementFunction(secondChain, function);
        var remainingPerformance = this.commonCreationService.createFunctionalChainInvolvementFunction(firstChain, remainingFunction);
        var firstMembership = firstPerformance.getOwningRelationship();
        var secondMembership = secondPerformance.getOwningRelationship();
        assertThat(firstChain.getOwnedFeature()).containsExactlyInAnyOrder(firstPerformance, remainingPerformance);
        assertThat(secondChain.getOwnedFeature()).containsExactly(secondPerformance);

        this.commonDeletionService.delete(function);

        assertThat(firstChain.getOwnedFeature()).containsExactly(remainingPerformance);
        assertThat(this.commonQueryService.getInvolvedFunctions(firstChain)).containsExactly(remainingFunction);
        assertThat(secondChain.getOwnedFeature()).isEmpty();
        assertThat(firstChain.getOwnedRelationship()).doesNotContain(firstMembership);
        assertThat(secondChain.getOwnedRelationship()).doesNotContain(secondMembership);
        assertThat(firstPerformance.eResource()).isNull();
        assertThat(secondPerformance.eResource()).isNull();
        assertThat(rootFunction.getOwnedElement()).contains(firstChain, secondChain, remainingFunction).doesNotContain(function);
    }

    @Test
    public void deleteActionShouldPreserveUnrelatedPerformActionsAndTheirChildren() {
        var mutationService = new MetamodelMutationElementService();
        var action = SysmlFactory.eINSTANCE.createActionUsage();
        var owner = SysmlFactory.eINSTANCE.createActionUsage();
        mutationService.addChildInParent(this.capellaModel.getElement(), action);
        mutationService.addChildInParent(this.capellaModel.getElement(), owner);
        this.commonUpdateService.setPerformAction(owner, action);
        var performance = (PerformActionUsage) owner.getOwnedFeature().getFirst();
        var membership = performance.getOwningRelationship();
        var child = SysmlFactory.eINSTANCE.createActionUsage();
        mutationService.addChildInParent(performance, child);

        this.commonDeletionService.delete(action);

        assertThat(action.eResource()).isNull();
        assertThat(owner.getOwnedFeature()).containsExactly(performance);
        assertThat(owner.getOwnedRelationship()).contains(membership);
        assertThat(performance.getOwnedElement()).contains(child);
        assertThat(this.commonQueryService.getPerformedAction(performance)).isEmpty();
    }

    @Test
    public void deleteFunctionShouldPreservePerformActionsWithoutInvolvementRoleInFunctionalChains() {
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var function = this.commonCreationService.createFunction(rootFunction);
        var chain = this.commonCreationService.createFunctionalChain(rootFunction, List.of());
        this.commonUpdateService.setPerformAction(chain, function);
        var performance = (PerformActionUsage) chain.getOwnedFeature().getFirst();
        var membership = performance.getOwningRelationship();

        this.commonDeletionService.delete(function);

        assertThat(chain.getOwnedFeature()).containsExactly(performance);
        assertThat(chain.getOwnedRelationship()).contains(membership);
        assertThat(this.commonQueryService.getPerformedAction(performance)).isEmpty();
    }

    @Test
    public void deleteFunctionalExchangeShouldRemoveItFromTheFunctionalChainsInvolvingIt() {
        FunctionsPackage functionsPackage = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage();
        ActionUsage rootFunction = functionsPackage.getRootFunction().getElement();

        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange1 = this.commonCreationService.createFunctionalExchange(function1, function2);

        ActionUsage function3 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange2 = this.commonCreationService.createFunctionalExchange(function2, function3);

        // functional exchange not involved in the chain.
        FlowUsage functionalExchange3 = this.commonCreationService.createFunctionalExchange(function3, function2);

        ActionUsage functionalChain = this.commonCreationService.createFunctionalChain(functionsPackage.getElement(), List.of(functionalExchange1, functionalExchange2));
        var secondChain = this.commonCreationService.createFunctionalChain(rootFunction, List.of(functionalExchange1));
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain)).containsExactly(functionalExchange1, functionalExchange2);
        var performances = this.commonQueryService.getInvolvedFunctionPerformActions(functionalChain);

        // Deleting an unrelated functional exchange doesn't change the functional chain.
        this.commonDeletionService.delete(functionalExchange3);
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain)).containsExactly(functionalExchange1, functionalExchange2);
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(functionalChain)).containsExactlyElementsOf(performances);

        this.commonDeletionService.delete(functionalExchange1);
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain)).containsExactly(functionalExchange2);
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(functionalChain)).containsExactlyElementsOf(performances);
        assertThat(this.commonQueryService.getInvolvedFunctions(secondChain)).containsExactlyInAnyOrder(function1, function2);

        this.commonDeletionService.delete(functionalExchange2);
        assertThat(this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain)).isEmpty();
        assertThat(this.commonQueryService.getInvolvedFunctionPerformActions(functionalChain)).containsExactlyElementsOf(performances);
    }

    @Test
    public void deleteFunctionalChainShouldNotDeleteTheInvolvedFunctionalExchangesAndFunctions() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange1 = this.commonCreationService.createFunctionalExchange(function1, function2);

        ActionUsage functionalChain = this.commonCreationService.createFunctionalChain(structurePackage, List.of(functionalExchange1));

        this.commonDeletionService.delete(functionalChain);

        assertThat(rootFunction.getOwnedElement()).contains(function1, function2, functionalExchange1);
    }

    @Test
    public void deleteFunctionalChainShouldRemoveTheReferenceToTheFunctionalChainFromTheInvolvedFunctionalExchangesAndFunctions() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        ActionUsage rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();

        ActionUsage function1 = this.commonCreationService.createFunction(rootFunction);
        ActionUsage function2 = this.commonCreationService.createFunction(rootFunction);
        FlowUsage functionalExchange1 = this.commonCreationService.createFunctionalExchange(function1, function2);

        ActionUsage functionalChain = this.commonCreationService.createFunctionalChain(structurePackage, List.of(functionalExchange1));

        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange1)).containsExactly(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function1)).containsExactly(functionalChain);
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function2)).containsExactly(functionalChain);

        this.commonDeletionService.delete(functionalChain);

        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange1)).isEmpty();
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function1)).isEmpty();
        assertThat(this.commonQueryService.getFunctionalChainsImpliedIn(function2)).isEmpty();
    }
}
