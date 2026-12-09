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

package org.eclipse.capella.diagram.pab.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.eclipse.capella.diagram.pab.view.services.PABDiagramService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.junit.jupiter.api.Test;

/**
 * Checks the creation contexts of the Physical Architecture Blank diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramServiceTests extends AbstractSemanticTests implements IDiagramTests {

    private final PABDiagramService pabDiagramService = new PABDiagramService();

    @Test
    public void canCreatePABDiagramShouldAcceptPhysicalStructureAndItsSubPackages() {
        var physicalArchitecture = this.capellaModel.getPhysicalArchitecturePerspective();
        var structure = physicalArchitecture.getStructurePackage().getElement();
        var data = physicalArchitecture.getDataPackage().getElement();
        var creationService = new CommonCreationService();
        var subPackage = creationService.createPackage(structure);
        var homonym = creationService.createPackage(data);
        homonym.setDeclaredName(structure.getDeclaredName());

        assertThat(new PAQueryService().getPhysicalStructurePackage(homonym)).get().isSameAs(structure);
        assertThat(this.pabDiagramService.canCreatePABDiagram(structure)).isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(subPackage)).isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(homonym)).isFalse();
    }

    @Test
    public void canCreatePABDiagramShouldAcceptPhysicalSystemComponentsAndActors() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var physicalSystem = structure.getOwnedElement().stream().filter(PartUsage.class::isInstance).map(PartUsage.class::cast).findFirst().orElseThrow();
        var creationService = new CommonCreationService();
        var libraryServices = new ArcadiaLibraryServices();
        var component = creationService.createComponent(structure);
        var nodeComponent = creationService.createComponent(structure);
        libraryServices.typeWithLibrary(nodeComponent, CommonQueryService.ARCADIA_PREFIX + "NodeComponent", SysmlPackage.eINSTANCE.getPartDefinition());
        var actor = creationService.createActor(structure);
        libraryServices.typeWithLibrary(actor, CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent", SysmlPackage.eINSTANCE.getPartDefinition());

        assertThat(new PAQueryService().isNodePhysicalComponent(nodeComponent)).isTrue();
        assertThat(new PAQueryService().isPhysicalActor(actor)).isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(physicalSystem)).as("Root Physical System").isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(component)).as("Plain Component under Structure").isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(nodeComponent)).as("NodeComponent").isTrue();
        assertThat(this.pabDiagramService.canCreatePABDiagram(actor)).as("Physical Actor").isTrue();
    }

    @Test
    public void canCreatePABDiagramShouldAcceptBehaviorComponentWithoutActorFlag() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var component = new CommonCreationService().createComponent(structure);
        new ArcadiaLibraryServices().typeWithLibrary(component, CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent", SysmlPackage.eINSTANCE.getPartDefinition());

        assertThat(new PAQueryService().isBehaviorPhysicalComponent(component)).isTrue();
        assertThat(new CommonQueryService().isComponentActor(component)).isFalse();
        assertThat(this.pabDiagramService.canCreatePABDiagram(component)).isTrue();
    }

    @Test
    public void canCreatePABDiagramShouldRejectArchitectureAndOtherPerspectiveStructurePackages() {
        assertThat(this.pabDiagramService.canCreatePABDiagram(this.capellaModel.getPhysicalArchitecturePerspective().getElement())).isFalse();
        assertThat(this.pabDiagramService.canCreatePABDiagram(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement())).isFalse();
    }
}
