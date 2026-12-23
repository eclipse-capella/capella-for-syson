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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.eclipse.capella.model.transverse.services.ArcadiaElementContentAdapter;
import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.LiteralBoolean;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.junit.jupiter.api.Test;

/**
 * Tests the semantic precondition for Node Physical Component creation.
 *
 * @author tbezierslafosse
 */
public class PAQueryServiceTests extends AbstractSemanticTests {

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final CommonCreationService creationService = new CommonCreationService();

    @Test
    public void isPhysicalComponentShouldAcceptRootNodesActorsAndBehaviors() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();

        assertThat(this.paQueryService.isPhysicalComponent(this.commonQueryService.getRootSystem(structure).orElseThrow())).isTrue();
        assertThat(this.paQueryService.isPhysicalComponent(mutations.createNodePhysicalComponentPA(structure))).isTrue();
        assertThat(this.paQueryService.isPhysicalComponent(mutations.createNodePhysicalActorPA(structure))).isTrue();
        assertThat(this.paQueryService.isPhysicalComponent(mutations.createBehaviorPhysicalComponentPA(structure))).isTrue();
        assertThat(this.paQueryService.isPhysicalComponent(structure)).isFalse();
    }

    @Test
    public void canContainComponentExchangeShouldAcceptPhysicalComponentsAndStructurePackage() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var node = new PAMutationService().createNodePhysicalComponentPA(structure);

        assertThat(this.paQueryService.canContainComponentExchange(node)).isTrue();
        assertThat(this.paQueryService.canContainComponentExchange(structure)).isTrue();
    }

    @Test
    public void getComponentAncestorsPAWhenPhysicalNaturesAreNestedShouldFollowOwnership() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var root = this.commonQueryService.getRootSystem(structure).orElseThrow();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var childNode = mutations.createNodePhysicalComponentPA(node);
        var childBehavior = mutations.createBehaviorPhysicalComponentPA(behavior);
        var actor = mutations.createNodePhysicalActorPA(node);

        assertThat(this.paQueryService.getComponentAncestorsPA(childNode)).containsExactly(node, root);
        assertThat(this.paQueryService.getComponentAncestorsPA(childBehavior)).containsExactly(behavior, root);
        assertThat(this.paQueryService.getComponentAncestorsPA(actor)).containsExactly(node, root);
    }

    @Test
    public void getComponentAncestorsPAWhenParentIsDeployedShouldFollowHostInsteadOfSemanticParent() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var root = this.commonQueryService.getRootSystem(structure).orElseThrow();
        var mutations = new PAMutationService();
        var host = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(behavior);

        assertThat(this.paQueryService.getComponentAncestorsPA(child)).containsExactly(behavior, root);
        mutations.deployBehaviorComponents(host, List.of(behavior));
        assertThat(this.paQueryService.getComponentAncestorsPA(child)).containsExactly(behavior, host, root);
        assertThat(this.paQueryService.getComponentAncestorsPA(root)).isEmpty();
        assertThat(behavior.getOwner()).isSameAs(root);
        assertThat(child.getOwner()).isSameAs(behavior);
    }

    @Test
    public void canCreatePhysicalFunctionWhenContextIsInvalidShouldReturnFalse() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var node = new PAMutationService().createNodePhysicalComponentPA(structure);
        assertThat(this.paQueryService.canCreatePhysicalFunction(node)).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalFunction(structure)).isFalse();
    }

    @Test
    public void canCreateComponentExchangePAWhenActorPortIsPhysicalShouldRejectEitherEnd() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var source = mutations.createNodePhysicalActorPA(structure);
        var target = mutations.createNodePhysicalActorPA(structure);
        var physical = mutations.createPhysicalPortPA(source);
        var component = this.creationService.createComponentPort(target, FeatureDirectionKind.INOUT);
        assertThat(this.paQueryService.canCreateComponentExchangePA(physical, component)).isFalse();
        assertThat(this.paQueryService.canCreateComponentExchangePA(component, physical)).isFalse();
        assertThat(this.paQueryService.canCreateComponentExchangePA(source, component)).isTrue();
    }

    @Test
    public void canCreatePhysicalBehaviorComponentWhenParentNatureVariesShouldAllowOnlyValidContainment() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var root = new CommonQueryService().getRootSystem(structure).orElseThrow();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var actor = mutations.createNodePhysicalActorPA(structure);
        assertThat(this.paQueryService.canCreatePhysicalBehaviorComponent(root)).isTrue();
        assertThat(this.paQueryService.canCreatePhysicalBehaviorComponent(node)).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalBehaviorComponent(behavior)).isTrue();
        assertThat(this.paQueryService.canCreatePhysicalBehaviorComponent(actor)).isFalse();
        new CommonUpdateService().setBooleanAttribute(actor, CommonQueryService.ARCADIA_PREFIX + CommonQueryService.ARCADIA_COMPONENT, CommonQueryService.ARCADIA_IS_HUMAN, true);
        assertThat(this.paQueryService.canCreatePhysicalBehaviorComponent(actor)).isFalse();
        assertThat(this.paQueryService.canCreateDeployedBehaviorComponent(actor)).isTrue();
    }

    @Test
    public void canCreateDeployedBehaviorComponentWhenHostHasPhysicalNatureShouldAllowHumanActorsAndRejectRoot() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var actor = mutations.createNodePhysicalActorPA(structure);
        new CommonUpdateService().setBooleanAttribute(actor, CommonQueryService.ARCADIA_PREFIX + CommonQueryService.ARCADIA_COMPONENT, CommonQueryService.ARCADIA_IS_HUMAN, true);
        assertThat(this.paQueryService.canCreateDeployedBehaviorComponent(node)).isTrue();
        assertThat(this.paQueryService.canCreateDeployedBehaviorComponent(behavior)).isTrue();
        assertThat(this.paQueryService.canCreateDeployedBehaviorComponent(actor)).isTrue();
        assertThat(this.paQueryService.canCreateDeployedBehaviorComponent(new CommonQueryService().getRootSystem(structure).orElseThrow())).isFalse();
    }

    @Test
    public void canSetPhysicalActorHumanWhenActorIsEmptyShouldReturnTrue() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = new PAMutationService().createNodePhysicalActorPA(structure);
        var component = new PAMutationService().createNodePhysicalComponentPA(structure);

        assertThat(this.paQueryService.canSetPhysicalActorHuman(actor)).isTrue();
        assertThat(this.paQueryService.canSetPhysicalActorHuman(component)).isFalse();
    }

    @Test
    public void canSetPhysicalActorHumanWhenActorContainsPhysicalChildShouldReturnFalse() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = new PAMutationService().createNodePhysicalActorPA(structure);
        new PAMutationService().createNodePhysicalComponentPA(actor);

        assertThat(this.paQueryService.canSetPhysicalActorHuman(actor)).isFalse();
    }

    @Test
    public void canCreatePhysicalNodeComponentWhenParentIsSystemOrNodeShouldReturnTrue() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = structure.getOwnedElement().stream().filter(new CommonQueryService()::isComponent).findFirst().orElseThrow();
        var node = new PAMutationService().createNodePhysicalComponentPA(structure);

        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(system)).isTrue();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(node)).isTrue();
    }

    @Test
    public void canCreatePhysicalNodeComponentWhenParentIsStructureOrSubPackageShouldReturnFalse() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var pkg = this.creationService.createPackage(structure);

        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(structure)).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(pkg)).isFalse();
    }

    @Test
    public void canCreatePhysicalNodeComponentWhenContextIsBehaviorOrPlainComponentShouldReturnFalse() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var plainComponent = this.creationService.createComponent(structure);
        var behavior = this.creationService.createComponent(structure);
        var libraryServices = new ArcadiaLibraryServices();
        libraryServices.typeWithLibrary(behavior, CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent", SysmlPackage.eINSTANCE.getPartDefinition());

        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(plainComponent)).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(behavior)).isFalse();
    }

    @Test
    public void canCreatePhysicalNodeComponentWhenContextIsOutsidePhysicalStructureShouldReturnFalse() {
        var physicalArchitecture = this.capellaModel.getPhysicalArchitecturePerspective();
        var otherStructure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var node = this.creationService.createComponent(otherStructure);
        new ArcadiaLibraryServices().typeWithArcadiaNodeComponent(node);

        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(physicalArchitecture.getElement())).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(physicalArchitecture.getDataPackage().getElement())).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(otherStructure)).isFalse();
        assertThat(this.paQueryService.canCreatePhysicalNodeComponent(node)).isFalse();
    }
    @Test
    public void isNodePhysicalActorWhenElementIsNodeActorShouldReturnTrueForHumanAndNonHuman() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = new PAMutationService().createNodePhysicalActorPA(structure);
        assertThat(this.paQueryService.isNodePhysicalActor(actor)).isTrue();
        new CommonUpdateService().setBooleanAttribute(actor,
                CommonQueryService.ARCADIA_PREFIX + CommonQueryService.ARCADIA_COMPONENT, CommonQueryService.ARCADIA_IS_HUMAN, true);
        assertThat(this.paQueryService.isNodePhysicalActor(actor)).isTrue();
    }

    @Test
    public void isNodePhysicalActorWhenElementIsNotNodeActorShouldReturnFalse() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var node = new PAMutationService().createNodePhysicalComponentPA(structure);
        var actor = new PAMutationService().createNodePhysicalActorPA(structure);
        new ArcadiaLibraryServices().typeWithLibrary(actor, CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent", SysmlPackage.eINSTANCE.getPartDefinition());
        assertThat(this.paQueryService.isNodePhysicalActor(node)).isFalse();
        assertThat(this.paQueryService.isNodePhysicalActor(actor)).isFalse();
        assertThat(this.paQueryService.isNodePhysicalActor(structure)).isFalse();
        assertThat(this.paQueryService.isNodePhysicalActor(null)).isFalse();
    }

    @Test
    public void getNodeComponentsWhenContextIsNestedShouldReturnNodesAcrossModelResource() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var child = mutations.createNodePhysicalComponentPA(node);
        var actor = mutations.createNodePhysicalActorPA(structure);
        mutations.createBehaviorPhysicalComponentPA(structure);

        assertThat(this.commonQueryService.getNodeComponents(child)).containsExactly(node, child, actor);
        var resourceSet = structure.eResource().getResourceSet();
        resourceSet.eAdapters().add(new ArcadiaElementContentAdapter(resourceSet));
        assertThat(this.commonQueryService.getNodeComponents(child)).containsExactly(node, child, actor);
        assertThat(this.commonQueryService.getNodeComponents(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement())).containsExactly(node, child, actor);
    }

    @Test
    public void getBehaviorComponentsWhenContextIsNodeShouldIncludeNestedAndDeployedComponents() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(behavior);
        var deployed = mutations.createDeployedBehaviorPhysicalComponentPA(node);

        assertThat(this.commonQueryService.getBehaviorComponents(node)).containsExactly(behavior, child, deployed);
        var resourceSet = structure.eResource().getResourceSet();
        resourceSet.eAdapters().add(new ArcadiaElementContentAdapter(resourceSet));
        assertThat(this.commonQueryService.getBehaviorComponents(node)).containsExactly(behavior, child, deployed);
        assertThat(this.commonQueryService.getBehaviorComponents(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement())).containsExactly(behavior, child, deployed);
    }
}
