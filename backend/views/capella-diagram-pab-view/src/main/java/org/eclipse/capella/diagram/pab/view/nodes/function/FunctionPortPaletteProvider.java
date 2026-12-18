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
package org.eclipse.capella.diagram.pab.view.nodes.function;

import java.util.List;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.capella.diagram.pab.view.edges.functionalexchange.FunctionalExchangeToolProvider;
import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.NodePalette;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.syson.diagram.common.view.DiagramDefaultToolsFactory;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provide palette for function ports in PAB.
 *
 * @author tbezierslafosse
 */
public class FunctionPortPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper;

    private final DiagramDefaultToolsFactory diagramDefaultToolsFactory;

    public FunctionPortPaletteProvider() {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.viewBuilderHelper = new ViewBuilders();
        this.diagramDefaultToolsFactory = new DiagramDefaultToolsFactory();
    }

    public NodePalette createNodePalette(NodeDescription nodeDescription, IViewDiagramElementFinder cache) {
        var deleteTool = this.diagramBuilderHelper.newDeleteTool()
                .name("Delete from Model")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf())
                        .build());

        return this.diagramBuilderHelper.newNodePalette()
                .deleteTool(deleteTool.build())
                .toolSections(this.createRelatedElementsToolSection(), this.diagramDefaultToolsFactory.createDefaultHideRevealNodeToolSection())
                .build();
    }

    private NodeToolSection createRelatedElementsToolSection() {
        NodeToolSection nodeToolSection = new RelatedElementsToolSectionProvider().createNodeToolSection();
        nodeToolSection.getNodeTools().add(new AllConnectedElementsToolProvider().createConnectedElementsTool());
        return nodeToolSection;
    }

    public List<EdgeTool> createEdgeTools(IViewDiagramElementFinder cache) {
        return List.of(new FunctionalExchangeToolProvider().createNewFunctionalExchangeTool(cache));
    }

}
