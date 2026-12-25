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

package org.eclipse.capella.diagram.sdfb.view.nodes.function;

import java.util.List;

import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.nodes.NodeDeleteFromDiagramToolProvider;
import org.eclipse.capella.common.view.diagram.services.SARepresentationDropServices;
import org.eclipse.capella.diagram.sdfb.view.edges.functionalexchange.FunctionalExchangeToolProvider;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DeleteTool;
import org.eclipse.sirius.components.view.diagram.DropNodeTool;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.sirius.components.view.diagram.LabelEditTool;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodePalette;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.sirius.components.view.emf.diagram.ViewDiagramDescriptionConverter;
import org.eclipse.syson.diagram.common.view.DiagramDefaultToolsFactory;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the Function node palette and the diagram-level Function creation tool.
 *
 * @author vblainobeo
 */
public class FunctionPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper;

    private final NodeDeleteFromDiagramToolProvider nodeDeleteFromDiagramToolProvider = new NodeDeleteFromDiagramToolProvider();

    public FunctionPaletteProvider() {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.viewBuilderHelper = new ViewBuilders();
    }

    public NodeTool createNewFunctionOnDiagramTool(IViewDiagramElementFinder cache) {
        return this.createNewFunctionTool(cache, "aql:diagram");
    }

    public NodePalette createNodePalette(IViewDiagramElementFinder cache) {
        var functionPortToolProvider = new FunctionPortToolProvider();
        return this.diagramBuilderHelper.newNodePalette()
                .nodeTools(this.createNewFunctionTool(cache, "aql:selectedNode"),
                        functionPortToolProvider.createNewInputFunctionPortNodeTool(),
                        functionPortToolProvider.createNewOutputFunctionPortNodeTool())
                .toolSections(this.createRelatedElementsToolSection(), new DiagramDefaultToolsFactory().createDefaultHideRevealNodeToolSection())
                .labelEditTool(this.createEditLabelTool())
                .deleteTool(this.createDeleteFromModelTool())
                .quickAccessTools(this.nodeDeleteFromDiagramToolProvider.getDeleteFromDiagramTool())
                .dropNodeTool(this.createDropFromDiagramTool(cache))
                .build();
    }

    private NodeTool createNewFunctionTool(IViewDiagramElementFinder cache, String parentViewExpression) {
        var nodeToolBuilder = this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name("New Function")
                .iconURLsExpression(FunctionNodeDescriptionProvider.ICON);

        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> nodeToolBuilder.body(
                this.viewBuilderHelper.newLet()
                        .variableName("newElement")
                        .valueExpression(ServiceMethod.of0(CommonCreationService::createFunction).aqlSelf())
                        .children(this.viewBuilderHelper.newChangeContext()
                            .expression("aql:newElement")
                            .children(this.diagramBuilderHelper.newCreateView()
                                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                                    .elementDescription(nodeDescription)
                                    .parentViewExpression(parentViewExpression)
                                    .semanticElementExpression(AQLConstants.AQL_SELF)
                                    .variableName("newInstanceView")
                                    .build())
                            .build())
                        .build()));
        return nodeToolBuilder.build();
    }

    private LabelEditTool createEditLabelTool() {
        return this.diagramBuilderHelper.newLabelEditTool()
                .name("Edit")
                .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of1(DiagramMutationLabelService::directEditNode).aqlSelf("newLabel"))
                        .build())
                .build();
    }

    private DeleteTool createDeleteFromModelTool() {
        return this.diagramBuilderHelper.newDeleteTool()
                .name("Delete from Model")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf())
                        .build())
                .build();
    }

    private DropNodeTool createDropFromDiagramTool(IViewDiagramElementFinder cache) {
        var tool = this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of6(SARepresentationDropServices::dropIntoSDFBFunction)
                                .aql("droppedElement", "droppedNode", "targetElement", "targetNode", IEditingContext.EDITING_CONTEXT,
                                        DiagramContext.DIAGRAM_CONTEXT, ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE))
                        .build());
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(tool::acceptedNodeTypes);
        return tool.build();
    }

    private NodeToolSection createRelatedElementsToolSection() {
        var section = new RelatedElementsToolSectionProvider().createNodeToolSection();
        var tools = new AllContainedElementsToolProvider();
        section.getNodeTools().add(tools.createContainedElementsTool());
        section.getNodeTools().add(tools.createRecursiveContainedElementsTool());
        section.getNodeTools().add(new AllConnectedElementsToolProvider().createConnectedElementsTool());
        return section;
    }

    public List<EdgeTool> createEdgeTools(IViewDiagramElementFinder cache) {
        return List.of(new FunctionalExchangeToolProvider().createNewFunctionalExchangeTool(cache));
    }
}
