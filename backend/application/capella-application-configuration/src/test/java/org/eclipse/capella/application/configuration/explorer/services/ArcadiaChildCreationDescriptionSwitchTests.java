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
package org.eclipse.capella.application.configuration.explorer.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ACTOR;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_BEHAVIOR_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_CAPABILITY;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGE_ITEM;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_FUNCTION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_FUNCTIONAL_CHAIN;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_MISSION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_NODE_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.FUNCTION_PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.REQUIREMENT;

import java.util.List;

import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.fixtures.ArcadiaPerspective;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.SysmlFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests allowed explorer child creation descriptions against real Capella models.
 *
 * @author tbezierslafosse
 */
public class ArcadiaChildCreationDescriptionSwitchTests extends AbstractSemanticTests {

    private final ArcadiaChildCreationDescriptionSwitch childCreationDescriptionSwitch = new ArcadiaChildCreationDescriptionSwitch();

    private final CommonCreationService creationService = new CommonCreationService();

    @Test
    public void doSwitchWhenContainerIsBehaviorShouldOfferOnlyBehaviorComponents() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var behavior = new org.eclipse.capella.model.services.physical.architecture.PAMutationService().createBehaviorPhysicalComponentPA(structure);
        assertThat(this.allowedTypes(behavior)).containsExactly(ARCADIA_BEHAVIOR_COMPONENT);
        var child = new CapellaChildCreationService().createCapellaChild(behavior, ARCADIA_BEHAVIOR_COMPONENT);
        assertThat(child.getOwner()).isSameAs(behavior);
        assertThat(new CommonQueryService().isBehaviorComponent(child)).isTrue();
    }

    @Test
    public void doSwitchWhenPackageHasCommonRoleShouldReturnAllowedChildren() {
        for (var perspective : this.perspectives()) {
            assertThat(this.allowedTypes(perspective.getRequirementsPackage().getElement())).containsExactly(REQUIREMENT, PACKAGE);
            assertThat(this.allowedTypes(perspective.getDataPackage().getElement())).containsExactly(ARCADIA_EXCHANGE_ITEM, PACKAGE);
            assertThat(this.allowedTypes(perspective.getInterfacesPackage().getElement())).containsExactly(ARCADIA_EXCHANGE_ITEM, PACKAGE);
        }
    }

    @Test
    public void doSwitchWhenPackageContainsCapabilitiesShouldOfferMissionsOnlyInSystemAnalysis() {
        assertThat(this.allowedTypes(this.capellaModel.getSystemAnalysisPerspective().getCapabilitiesPackage().getElement()))
                .containsExactly(ARCADIA_CAPABILITY, ARCADIA_MISSION, PACKAGE);
        for (var perspective : List.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getLogicalArchitecturePerspective(),
                this.capellaModel.getPhysicalArchitecturePerspective())) {
            assertThat(this.allowedTypes(perspective.getCapabilitiesPackage().getElement())).containsExactly(ARCADIA_CAPABILITY, PACKAGE);
        }
    }

    @Test
    public void doSwitchWhenRootFunctionExistsShouldOfferNoChildren() {
        for (var perspective : this.perspectives()) {
            assertThat(this.allowedTypes(perspective.getFunctionsPackage().getElement())).isEmpty();
        }
    }

    @Test
    public void doSwitchWhenRootFunctionIsMissingShouldOfferOnlyRootFunction() {
        for (var perspective : this.perspectives()) {
            EcoreUtil.remove(perspective.getFunctionsPackage().getRootFunction().getElement().eContainer());

            assertThat(this.allowedTypes(perspective.getFunctionsPackage().getElement())).containsExactly(ARCADIA_FUNCTION);
        }
    }

    @Test
    public void doSwitchWhenContainerIsFunctionOrFunctionSubPackageShouldReturnFunctionOptions() {
        for (var perspective : this.perspectives()) {
            var root = perspective.getFunctionsPackage().getRootFunction().getElement();
            var pkg = this.creationService.createPackage(root);
            pkg.setDeclaredName("Renamed function package");
            var nested = this.creationService.createPackage(pkg);

            for (var container : List.of(root, pkg, nested)) {
                assertThat(this.allowedTypes(container)).containsExactly(ARCADIA_FUNCTION, FUNCTION_PACKAGE, ARCADIA_FUNCTIONAL_CHAIN);
            }
        }
    }

    @Test
    public void doSwitchWhenContainerIsOperationalStructurePackageShouldOfferEntitiesActorsAndPackages() {
        this.assertStructurePackageTypes(this.capellaModel.getOperationalAnalysisPerspective(), ARCADIA_COMPONENT, ARCADIA_ACTOR, PACKAGE);
    }

    @Test
    public void doSwitchWhenContainerIsSystemStructurePackageShouldOfferActorsOnlyAtRoot() {
        var structure = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var pkg = this.creationService.createPackage(structure);
        pkg.setDeclaredName("Renamed structure package");
        var nested = this.creationService.createPackage(pkg);

        assertThat(this.allowedTypes(structure)).containsExactlyInAnyOrder(ARCADIA_ACTOR, PACKAGE);
        for (var container : List.of(pkg, nested)) {
            assertThat(this.allowedTypes(container)).containsExactly(PACKAGE);
        }
    }

    @Test
    public void doSwitchWhenContainerIsLogicalStructurePackageShouldOfferComponentsActorsAndPackages() {
        this.assertStructurePackageTypes(this.capellaModel.getLogicalArchitecturePerspective(), ARCADIA_COMPONENT, ARCADIA_ACTOR, PACKAGE);
    }

    @Test
    public void doSwitchWhenContainerIsPhysicalStructurePackageShouldOfferActorsAndPackages() {
        this.assertStructurePackageTypes(this.capellaModel.getPhysicalArchitecturePerspective(), ARCADIA_ACTOR, PACKAGE);
    }

    @Test
    public void doSwitchWhenContainerIsOperationalParticipantShouldOfferEntitiesAndActors() {
        var structure = this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement();

        assertThat(this.allowedTypes(this.creationService.createComponent(structure))).containsExactly(ARCADIA_COMPONENT, ARCADIA_ACTOR);
        assertThat(this.allowedTypes(this.creationService.createActor(structure))).containsExactly(ARCADIA_COMPONENT, ARCADIA_ACTOR);
    }

    @Test
    public void doSwitchWhenContainerIsSystemParticipantShouldRespectActorFlag() {
        var structure = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();

        assertThat(this.allowedTypes(this.creationService.createComponent(structure))).containsExactly(ARCADIA_ACTOR);
        assertThat(this.allowedTypes(this.creationService.createActor(structure))).containsExactly(ARCADIA_ACTOR);
    }

    @Test
    public void doSwitchWhenContainerIsLogicalParticipantShouldRespectActorFlag() {
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();

        assertThat(this.allowedTypes(this.creationService.createComponent(structure))).containsExactly(ARCADIA_COMPONENT, ARCADIA_ACTOR);
        assertThat(this.allowedTypes(this.creationService.createActor(structure))).containsExactly(ARCADIA_ACTOR);
    }

    @Test
    public void doSwitchWhenContainerIsPhysicalSystemOrNodeComponentShouldOfferNodeComponentsAndActors() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = structure.getOwnedElement().stream().filter(new CommonQueryService()::isComponent).findFirst().orElseThrow();
        var component = this.creationService.createComponent(structure);
        var nodeComponent = this.creationService.createComponent(structure);
        new ArcadiaLibraryServices().typeWithArcadiaNodeComponent(nodeComponent);

        assertThat(this.allowedTypes(system)).containsExactly(ARCADIA_NODE_COMPONENT, ARCADIA_BEHAVIOR_COMPONENT, ARCADIA_ACTOR);
        assertThat(this.allowedTypes(component)).isEmpty();
        assertThat(this.allowedTypes(nodeComponent)).containsExactly(ARCADIA_NODE_COMPONENT, ARCADIA_ACTOR);
    }

    @Test
    public void doSwitchWhenContainerIsPhysicalActorShouldOfferChildrenOnlyForNonHumanActors() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var actor = new CapellaChildCreationService().createCapellaChild(structure, ARCADIA_ACTOR);
        assertThat(new org.eclipse.capella.model.services.physical.architecture.PAQueryService().isNodePhysicalActor(actor)).isTrue();
        assertThat(actor.getOwner()).isSameAs(structure);
        assertThat(this.allowedTypes(actor)).containsExactly(ARCADIA_NODE_COMPONENT, ARCADIA_ACTOR);
        new CommonUpdateService().setBooleanAttribute((org.eclipse.syson.sysml.PartUsage) actor, CommonQueryService.ARCADIA_PREFIX + ARCADIA_COMPONENT, CommonQueryService.ARCADIA_IS_HUMAN, true);
        assertThat(this.allowedTypes(actor)).isEmpty();
    }

    @Test
    public void doSwitchWhenContainerIsHumanActorShouldOfferNoChildren() {
        for (var perspective : this.perspectives()) {
            var actor = this.creationService.createActor(perspective.getStructurePackage().getElement());
            new CommonUpdateService().setBooleanAttribute(actor, CommonQueryService.ARCADIA_PREFIX + ARCADIA_COMPONENT, CommonQueryService.ARCADIA_IS_HUMAN, true);

            assertThat(this.allowedTypes(actor)).isEmpty();
        }
    }

    @Test
    public void doSwitchWhenContainerHasNoCreationOptionsShouldReturnEmptyList() {
        for (var perspective : this.perspectives()) {
            var chain = this.creationService.createFunctionalChain(perspective.getFunctionsPackage().getRootFunction().getElement(), List.of());

            assertThat(this.allowedTypes(perspective.getElement())).isEmpty();
            assertThat(this.allowedTypes(chain)).isEmpty();
        }
        assertThat(this.allowedTypes(SysmlFactory.eINSTANCE.createPackage())).isEmpty();
    }

    @Test
    public void doSwitchWhenPackagesHaveCommonRolesShouldPreserveRolePrecedence() {
        for (var perspective : this.perspectives()) {
            var structurePackage = this.creationService.createPackage(perspective.getStructurePackage().getElement());
            structurePackage.setDeclaredName(CommonQueryService.REQUIREMENTS_PACKAGE);
            assertThat(this.allowedTypes(structurePackage)).containsExactly(REQUIREMENT, PACKAGE);

            structurePackage.setDeclaredName(CommonQueryService.CAPABILITIES_PACKAGE);
            assertThat(this.allowedTypes(structurePackage))
                    .containsExactlyElementsOf(this.allowedTypes(perspective.getCapabilitiesPackage().getElement()));

            var functionPackage = this.creationService.createPackage(perspective.getFunctionsPackage().getRootFunction().getElement());
            functionPackage.setDeclaredName(CommonQueryService.REQUIREMENTS_PACKAGE);
            assertThat(this.allowedTypes(functionPackage)).containsExactly(ARCADIA_FUNCTION, FUNCTION_PACKAGE, ARCADIA_FUNCTIONAL_CHAIN);
        }
    }

    private void assertStructurePackageTypes(ArcadiaPerspective perspective, String... expectedTypes) {
        var structure = perspective.getStructurePackage().getElement();
        var pkg = this.creationService.createPackage(structure);
        pkg.setDeclaredName("Renamed structure package");
        var nested = this.creationService.createPackage(pkg);

        for (var container : List.of(structure, pkg, nested)) {
            assertThat(this.allowedTypes(container)).containsExactlyInAnyOrder(expectedTypes);
        }
    }

    private List<ArcadiaPerspective> perspectives() {
        return List.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective());
    }

    private List<String> allowedTypes(Element container) {
        return this.childCreationDescriptionSwitch.doSwitch(container).stream()
                .map(description -> description.id().substring(CapellaEditService.ID_PREFIX.length()))
                .toList();
    }
}
