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

import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.junit.jupiter.api.Test;

/**
 * Tests the parent selection for Physical Architecture component creation.
 *
 * @author tbezierslafosse
 */
public class PAMutationServiceTests extends AbstractSemanticTests {

    private final PAMutationService paMutationService = new PAMutationService();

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
        assertThat(new PAQueryService().isNodePhysicalComponent(component)).isTrue();
    }
}
