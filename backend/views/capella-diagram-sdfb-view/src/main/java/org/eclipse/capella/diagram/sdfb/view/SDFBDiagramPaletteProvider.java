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

import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.services.SARepresentationDropServices;
import org.eclipse.capella.diagram.sdfb.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.function.FunctionPaletteProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.functionalchain.FunctionalChainToolProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.requirement.RequirementToolProvider;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramGraphicalDropService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DiagramPalette;
import org.eclipse.sirius.components.view.diagram.DiagramToolSection;
import org.eclipse.sirius.components.view.diagram.DropNodeTool;
import org.eclipse.sirius.components.view.diagram.DropTool;
import org.eclipse.sirius.components.view.emf.diagram.ViewDiagramDescriptionConverter;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Composes the tools available on the SDFB diagram background.
 *
 * @author vblainobeo
 */
public class SDFBDiagramPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper = new ViewBuilders();

    public SDFBDiagramPaletteProvider() {
        this.diagramBuilderHelper = new DiagramBuilders();
    }

    public DiagramPalette createDiagramPalette(IViewDiagramElementFinder cache) {
        var functionPaletteProvider = new FunctionPaletteProvider();
        var requirementToolProvider = new RequirementToolProvider();
        var functionalChainToolProvider = new FunctionalChainToolProvider();
        return this.diagramBuilderHelper.newDiagramPalette()
                .nodeTools(functionPaletteProvider.createNewFunctionOnDiagramTool(cache),
                        requirementToolProvider.createNewRequirementNodeTool(cache),
                        functionalChainToolProvider.createNewFunctionalChainNodeTool(cache))
                .toolSections(this.createRelatedElementsToolSection())
                .dropTool(this.createDropFromExplorerTool())
                .dropNodeTool(this.createDropFromDiagramTool(cache))
                .build();
    }

    private DiagramToolSection createRelatedElementsToolSection() {
        var relatedElementToolSection = new RelatedElementsToolSectionProvider().createDiagramToolSection();
        AllContainedElementsToolProvider allContainedElementsToolProvider = new AllContainedElementsToolProvider();
        relatedElementToolSection.getNodeTools().add(allContainedElementsToolProvider.createContainedElementsTool());
        relatedElementToolSection.getNodeTools().add(allContainedElementsToolProvider.createRecursiveContainedElementsTool());
        return relatedElementToolSection;
    }

    private DropTool createDropFromExplorerTool() {
        return this.diagramBuilderHelper.newDropTool()
                .name("Drop from Explorer")
                .body(new ViewBuilders().newChangeContext()
                        .expression(ServiceMethod.of4(SARepresentationDropServices::dropIntoDiagramFromExplorer)
                                .aqlSelf(Node.SELECTED_NODE, IEditingContext.EDITING_CONTEXT, DiagramContext.DIAGRAM_CONTEXT,
                                        ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE))
                        .build())
                .build();
    }

    private DropNodeTool createDropFromDiagramTool(IViewDiagramElementFinder cache) {
        var tool = this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of6(SDFBDiagramGraphicalDropService::dropIntoFunction)
                                .aql("droppedElement", "droppedNode", "targetElement", "targetNode", IEditingContext.EDITING_CONTEXT,
                                        DiagramContext.DIAGRAM_CONTEXT, ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE))
                        .build());
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(tool::acceptedNodeTypes);
        return tool.build();
    }
}
