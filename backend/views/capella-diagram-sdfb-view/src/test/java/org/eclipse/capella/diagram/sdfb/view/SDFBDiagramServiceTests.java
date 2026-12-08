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

package org.eclipse.capella.diagram.sdfb.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Package;
import org.junit.jupiter.api.Test;

/**
 * Tests the SDFB diagram services.
 *
 * @author vblainobeo
 */
public class SDFBDiagramServiceTests extends AbstractSemanticTests implements IDiagramTests {

    private final SDFBDiagramService sdfbDiagramService = new SDFBDiagramService();

    @Test
    public void canCreateSDFBDiagramShouldReturnTrueOnSAFunction() {
        ActionUsage function = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        assertThat(this.sdfbDiagramService.canCreateSDFBDiagram(function)).isTrue();
    }

    @Test
    public void canCreateSDFBDiagramShouldReturnFalseOnInvalidElements() {
        Package saFunctionsPackage = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getElement();
        assertThat(this.sdfbDiagramService.canCreateSDFBDiagram(saFunctionsPackage)).isFalse();

        Package nonSAFunctionsPackage = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getElement();
        assertThat(this.sdfbDiagramService.canCreateSDFBDiagram(nonSAFunctionsPackage)).isFalse();

        ActionUsage nonSAFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        assertThat(this.sdfbDiagramService.canCreateSDFBDiagram(nonSAFunction)).isFalse();
    }

    @Test
    public void getSDFBFunctionCandidatesShouldOnlyIncludeDirectChildrenOfTheParentFunction() {
        var creationService = new CommonCreationService();
        var root = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var context = creationService.createFunction(root);
        var neighbor = creationService.createFunction(root);
        var child = creationService.createFunction(context);
        creationService.createFunction(child);

        assertThat(this.sdfbDiagramService.getSDFBFunctionCandidates(context))
                .containsExactly(child);
        assertThat(this.sdfbDiagramService.getSDFBFunctionCandidates(root))
                .contains(context, neighbor)
                .doesNotContain(child);
    }
}
