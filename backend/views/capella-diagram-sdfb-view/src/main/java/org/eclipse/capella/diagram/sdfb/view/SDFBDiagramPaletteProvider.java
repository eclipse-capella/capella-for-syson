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

import java.util.Objects;

import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.diagram.sdfb.view.node.function.FunctionPaletteProvider;
import org.eclipse.capella.diagram.sdfb.view.node.requirement.RequirementToolProvider;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DiagramPalette;

/**
 * Composes the tools available on the SDFB diagram background.
 *
 * @author vblainobeo
 */
public class SDFBDiagramPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    public SDFBDiagramPaletteProvider(DiagramBuilders diagramBuilderHelper) {
        this.diagramBuilderHelper = Objects.requireNonNull(diagramBuilderHelper);
    }

    public DiagramPalette createDiagramPalette(IViewDiagramElementFinder cache) {
        var functionPaletteProvider = new FunctionPaletteProvider(this.diagramBuilderHelper, new ViewBuilders());
        var requirementPaletteProvider = new RequirementToolProvider(new ViewBuilders(), this.diagramBuilderHelper);
        var relatedElements = new RelatedElementsToolSectionProvider().createDiagramToolSection();
        relatedElements.getNodeTools().add(new AllContainedElementsToolProvider().createContainedElementsTool());
        return this.diagramBuilderHelper.newDiagramPalette()
                .nodeTools(functionPaletteProvider.createNewFunctionOnDiagramTool(cache),
                        requirementPaletteProvider.createNewRequirementNodeTool(cache))
                .toolSections(relatedElements)
                .dropTool(this.diagramBuilderHelper.newDropTool().build())
                .build();
    }
}
