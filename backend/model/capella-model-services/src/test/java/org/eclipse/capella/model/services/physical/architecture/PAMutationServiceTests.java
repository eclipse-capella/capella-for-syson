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
package org.eclipse.capella.model.services.physical.architecture;


import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the parent selection for Physical Architecture component creation.
 *
 * @author tbezierslafosse
 */
public class PAMutationServiceTests extends AbstractSemanticTests {

    private final PAMutationService paMutationService = new PAMutationService();

    @Test
    public void setDeployingHostShouldPreserveDeploymentAndSemanticOwner() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var query = new PAQueryService();
        var host = this.paMutationService.createBehaviorPhysicalComponentPA(structure);
        var target = this.paMutationService.createNodePhysicalComponentPA(structure);
        var behavior = this.paMutationService.createDeployedBehaviorPhysicalComponentPA(host);
        var owner = behavior.getOwner();
        var deployment = query.getDeploymentAllocations(host).getFirst();

        assertThat(this.paMutationService.setDeployingHost(behavior, target)).isTrue();

        assertThat(query.getDeploymentAllocations(host)).isEmpty();
        assertThat(query.getDeploymentAllocations(target)).containsExactly(deployment);
        assertThat(query.getDeployingHost(behavior)).contains(target);
        assertThat(behavior.getOwner()).isSameAs(owner);
    }

    @Test
    public void setDeployingHostWhenTargetIsDeployedOnBehaviorShouldRejectCycle() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var host = this.paMutationService.createNodePhysicalComponentPA(structure);
        var behavior = this.paMutationService.createDeployedBehaviorPhysicalComponentPA(host);
        var child = this.paMutationService.createDeployedBehaviorPhysicalComponentPA(behavior);

        assertThat(this.paMutationService.setDeployingHost(behavior, child)).isFalse();
        assertThat(new PAQueryService().getDeployingHost(behavior)).contains(host);
    }

    @Test
    public void createComponentExchangePAWithComponentsAndPortsShouldReuseEndpointsAndStoreInCommonParent() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var parent = this.paMutationService.createBehaviorPhysicalComponentPA(structure);
        var source = this.paMutationService.createBehaviorPhysicalComponentPA(parent);
        var target = this.paMutationService.createBehaviorPhysicalComponentPA(parent);
        var query = new CommonQueryService();
        var exchange = this.paMutationService.createComponentExchangePA(source, target);
        var sourcePort = query.getComponentExchangeSource(exchange);
        var targetPort = query.getComponentExchangeTarget(exchange);
        assertThat(exchange.getOwner()).isSameAs(parent);
        assertThat(exchange.getName()).startsWith("CE ");
        assertThat(query.isComponentExchange(exchange)).isTrue();
        assertThat(sourcePort.getOwner()).isSameAs(source);
        assertThat(sourcePort.getDirection()).isEqualTo(FeatureDirectionKind.OUT);
        assertThat(targetPort.getOwner()).isSameAs(target);
        assertThat(targetPort.getDirection()).isEqualTo(FeatureDirectionKind.IN);
        assertThat(query.getComponentExchangeSource(this.paMutationService.createComponentExchangePA(sourcePort, targetPort))).isSameAs(sourcePort);
        assertThat(query.getComponentExchangeSource(this.paMutationService.createComponentExchangePA(sourcePort, target))).isSameAs(sourcePort);
        assertThat(query.getComponentExchangeTarget(this.paMutationService.createComponentExchangePA(source, targetPort))).isSameAs(targetPort);
    }

    @Test
    public void createDeployedBehaviorPhysicalComponentPAWhenHostIsNodeShouldCreateAllocationWithoutContainment() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var host = this.paMutationService.createNodePhysicalComponentPA(structure);
        var component = this.paMutationService.createDeployedBehaviorPhysicalComponentPA(host);
        assertThat(component.getOwner()).isSameAs(new CommonQueryService().getRootSystem(structure).orElseThrow());
        assertThat(new CommonQueryService().isBehaviorComponent(component)).isTrue();
        var allocation = host.getOwnedElement().stream().filter(org.eclipse.syson.sysml.AllocationUsage.class::isInstance)
                .map(org.eclipse.syson.sysml.AllocationUsage.class::cast).findFirst().orElseThrow();
        assertThat(allocation.getOwner()).isSameAs(host);
        assertThat(new CommonQueryService().checkType(allocation, CommonQueryService.ARCADIA_PREFIX + "Deployment")).isTrue();
        assertThat(new org.eclipse.syson.model.services.aql.ModelQueryAQLService().getTargetAllocateEdge(allocation)).isSameAs(host);
        assertThat(new org.eclipse.syson.model.services.aql.ModelQueryAQLService().getSourceAllocateEdge(allocation)).isSameAs(component);
    }

    @Test
    public void createBehaviorPhysicalComponentPAWhenContextIsStructureShouldCreateNestedBehaviorComponents() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var parent = this.paMutationService.createBehaviorPhysicalComponentPA(structure);
        var child = this.paMutationService.createBehaviorPhysicalComponentPA(parent);
        assertThat(new CommonQueryService().isBehaviorComponent(parent)).isTrue();
        assertThat(parent.getName()).startsWith("PC ");
        assertThat(new CommonQueryService().isRootSystem(parent.getOwner())).isTrue();
        assertThat(child.getOwner()).isSameAs(parent);
    }

    @Test
    public void createNodePhysicalComponentPAWhenContextIsStructurePackageShouldUseRootSystem() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = new CommonQueryService().getRootSystem(structure).orElseThrow();

        var component = this.paMutationService.createNodePhysicalComponentPA(structure);

        assertThat(component.getOwner()).isSameAs(system);
        assertThat(structure.getOwnedElement()).doesNotContain(component);
    }

    @Test
    public void createNodePhysicalComponentPAWhenParentIsPlainComponentShouldFallBackToSystem() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = new CommonQueryService().getRootSystem(structure).orElseThrow();
        var parent = new CommonCreationService().createComponent(structure);

        var component = this.paMutationService.createNodePhysicalComponentPA(parent);

        assertThat(component.getOwner()).isSameAs(system);
        assertThat(parent.getOwnedElement()).doesNotContain(component);
    }

    @Test
    public void createNodePhysicalComponentPAWhenParentIsNodeComponentShouldKeepSelectedParent() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var parent = this.paMutationService.createNodePhysicalComponentPA(structure);

        var component = this.paMutationService.createNodePhysicalComponentPA(parent);

        assertThat(component.getOwner()).isSameAs(parent);
        assertThat(new CommonQueryService().isNodeComponent(component)).isTrue();
    }
    @Test
    public void createNodePhysicalActorPAInStructureShouldCreateNodeActorInStructure() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = this.paMutationService.createNodePhysicalActorPA(structure);
        assertThat(actor.getOwner()).isSameAs(structure);
        assertThat(actor.getName()).startsWith("PA ");
        assertThat(new CommonQueryService().isNodeComponent(actor)).isTrue();
        assertThat(new CommonQueryService().isComponentActor(actor)).isTrue();
        assertThat(new CommonQueryService().isComponentHumanActor(actor)).isFalse();
    }

    @Test
    public void createNodePhysicalActorPAUnderBehaviorShouldFallBackToStructure() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var parent = new CommonCreationService().createComponent(structure);
        new ArcadiaLibraryServices().typeWithLibrary(parent,
                CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent", SysmlPackage.eINSTANCE.getPartDefinition());
        var actor = this.paMutationService.createNodePhysicalActorPA(parent);
        assertThat(actor.getOwner()).isSameAs(structure);
        assertThat(new PAQueryService().isNodePhysicalActor(actor)).isTrue();
    }

    @Test
    public void createNodePhysicalActorPAWhenContextIsRootOrNodeShouldUseAppropriateContainer() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = new CommonQueryService().getRootSystem(structure).orElseThrow();
        assertThat(this.paMutationService.createNodePhysicalActorPA(system).getOwner()).isSameAs(system);
        var node = this.paMutationService.createNodePhysicalComponentPA(structure);
        assertThat(this.paMutationService.createNodePhysicalActorPA(node).getOwner()).isSameAs(node);
    }
    @Test
    public void createPhysicalFunctionPAWhenContextIsBehaviorShouldStoreUnderRootAndAllocateDescendants() {
        var perspective = this.capellaModel.getPhysicalArchitecturePerspective();
        var component = this.paMutationService.createBehaviorPhysicalComponentPA(perspective.getStructurePackage().getElement());
        var function = this.paMutationService.createPhysicalFunctionPA(component);
        var child = this.paMutationService.createPhysicalFunctionPA(function);
        var grandchild = this.paMutationService.createPhysicalFunctionPA(child);
        assertThat(function.getOwner()).isSameAs(perspective.getFunctionsPackage().getRootFunction().getElement());
        assertThat(function.getName()).startsWith("Function ");
        assertThat(child.getOwner()).isSameAs(function);
        assertThat(grandchild.getOwner()).isSameAs(child);
        assertThat(new CommonQueryService().getAllocatedFunctions(component)).containsExactly(function, child, grandchild);
    }

    @Test
    public void createPhysicalFunctionPAWhenContextIsDeployedBehaviorShouldAllocateBehaviorRatherThanHost() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var host = this.paMutationService.createNodePhysicalComponentPA(structure);
        var behavior = this.paMutationService.createDeployedBehaviorPhysicalComponentPA(host);
        var function = this.paMutationService.createPhysicalFunctionPA(behavior);
        assertThat(new PAQueryService().getPhysicalFunctionAllocatingComponent(function)).contains(behavior);
        assertThat(new CommonQueryService().getAllocatedFunctions(host)).isEmpty();
    }

    @Test
    public void createPhysicalFunctionPAWhenContextIsActorShouldSupportHumanAndNonHuman() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = this.paMutationService.createNodePhysicalActorPA(structure);
        var function = this.paMutationService.createPhysicalFunctionPA(actor);
        new CommonUpdateService().setBooleanAttribute(actor,
                CommonQueryService.ARCADIA_PREFIX + "Component", "isHuman", true);
        assertThat(new CommonQueryService().isComponentHumanActor(actor)).isTrue();
        var humanFunction = this.paMutationService.createPhysicalFunctionPA(actor);
        assertThat(new CommonQueryService().getAllocatedFunctions(actor)).containsExactly(function, humanFunction);
    }

    @Test
    public void createPhysicalFunctionPAWhenParentIsUnallocatedShouldCreateUnallocatedSubFunction() {
        var parent = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var child = this.paMutationService.createPhysicalFunctionPA(parent);
        assertThat(child.getOwner()).isSameAs(parent);
        assertThat(new PAQueryService().getPhysicalFunctionAllocatingComponent(child)).isEmpty();
    }

}
