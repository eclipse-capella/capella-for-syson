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
package org.eclipse.capella.diagram.lab.view.nodes.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.nodes.NodeDeleteFromDiagramToolProvider;
import org.eclipse.capella.common.view.diagram.services.LARepresentationDropServices;
import org.eclipse.capella.diagram.lab.view.edges.componentexchange.ComponentExchangeToolProvider;
import org.eclipse.capella.diagram.lab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DropNodeTool;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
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
 * Provide Palette for Component nodes.
 *
 * @author frouene
 */
public class ComponentPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper;

    private final NodeDeleteFromDiagramToolProvider nodeDeleteFromDiagramToolProvider;

    private final DiagramDefaultToolsFactory diagramDefaultToolsFactory;

    public ComponentPaletteProvider(NodeDeleteFromDiagramToolProvider nodeDeleteFromDiagramToolProvider) {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.viewBuilderHelper = new ViewBuilders();
        this.nodeDeleteFromDiagramToolProvider = Objects.requireNonNull(nodeDeleteFromDiagramToolProvider);
        this.diagramDefaultToolsFactory = new DiagramDefaultToolsFactory();
    }

    public NodePalette createNodePalette(NodeDescription nodeDescription, IViewDiagramElementFinder cache) {
        var deleteTool = this.diagramBuilderHelper.newDeleteTool()
                .name("Delete from Model")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf())
                        .build());

        var labelEditTool = this.diagramBuilderHelper.newLabelEditTool()
                .name("Edit")
                .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.<DiagramMutationLabelService, Element, String>of1(DiagramMutationLabelService::directEdit)
                                .aqlSelf("newLabel"))
                        .build());

        return this.diagramBuilderHelper.newNodePalette()
                .deleteTool(deleteTool.build())
                .labelEditTool(labelEditTool.build())
                .quickAccessTools(this.nodeDeleteFromDiagramToolProvider.getDeleteFromDiagramTool())
                .dropNodeTool(this.createDropFromDiagramTool(cache))
                .nodeTools(this.createNewFunctionNodeTool(cache),
                        new ComponentToolProvider().createNewComponentNodeTool(cache),
                        new ComponentToolProvider().createNewActorComponentNodeTool(cache),
                        this.createNewComponentPortNodeTool("New Input Port", "/icons/full/obj16/InFlowPort.svg", "sysml::FeatureDirectionKind::_in"),
                        this.createNewComponentPortNodeTool("New Output Port", "/icons/full/obj16/OutFlowPort.svg", "sysml::FeatureDirectionKind::out"),
                        this.createNewComponentPortNodeTool("New InOut Port", "/icons/full/obj16/InOutFlowPort.svg", "sysml::FeatureDirectionKind::inout"))
                .toolSections(this.createRelatedElementsToolSection(), this.diagramDefaultToolsFactory.createDefaultHideRevealNodeToolSection())
                .build();
    }

    private NodeToolSection createRelatedElementsToolSection() {
        NodeToolSection nodeToolSection = new RelatedElementsToolSectionProvider().createNodeToolSection();
        AllContainedElementsToolProvider allContainedElementsToolProvider = new AllContainedElementsToolProvider();
        nodeToolSection.getNodeTools().add(allContainedElementsToolProvider.createContainedElementsTool());
        nodeToolSection.getNodeTools().add(allContainedElementsToolProvider.createRecursiveContainedElementsTool());
        nodeToolSection.getNodeTools().add(new AllConnectedElementsToolProvider().createConnectedElementsTool());
        return nodeToolSection;
    }

    public List<EdgeTool> createEdgeTools(IViewDiagramElementFinder cache) {
        return List.of(new ComponentExchangeToolProvider().createNewComponentExchangeTool(cache));
    }

    private DropNodeTool createDropFromDiagramTool(IViewDiagramElementFinder cache) {
        var dropElementFromDiagram = this.viewBuilderHelper.newChangeContext()
                .expression(ServiceMethod.of6(LARepresentationDropServices::dropIntoComponentFromDiagram)
                        .aql("droppedElement",
                                "droppedNode", "targetElement", "targetNode", CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT,
                                ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE
                        ));
        return this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .acceptedNodeTypes(this.getDroppableNodes(cache).toArray(NodeDescription[]::new))
                .body(dropElementFromDiagram.build())
                .build();
    }

    private List<NodeDescription> getDroppableNodes(IViewDiagramElementFinder cache) {
        var droppableNodes = new ArrayList<NodeDescription>();
        cache.getNodeDescription(ComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(droppableNodes::add);
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(droppableNodes::add);
        return droppableNodes;
    }

    private NodeTool createNewFunctionNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name("New Function")
                .iconURLsExpression("/icons/full/obj16/LogicalFunction.svg");

        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {

            nodeToolBuilder.body(this.viewBuilderHelper.newLet()
                    .variableName("newElement")
                    .valueExpression(ServiceMethod.of0(CommonCreationService::createFunction).aqlSelf())
                    .children(this.viewBuilderHelper.newChangeContext()
                        .expression("aql:newElement")
                        .children(this.diagramBuilderHelper.newCreateView()
                                .containmentKind(NodeContainmentKind.CHILD_NODE)
                                .elementDescription(nodeDescription)
                                .parentViewExpression("aql:selectedNode")
                                .semanticElementExpression(AQLConstants.AQL_SELF)
                                .variableName("newInstanceView").build())
                        .build())
                    .build());
        });

        return nodeToolBuilder.build();
    }

    private NodeTool createNewComponentPortNodeTool(String name, String icon, String direction) {
        var nodeToolBuilder = this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name(name)
                .iconURLsExpression(icon);

        nodeToolBuilder.body(this.viewBuilderHelper.newLet()
                .variableName("newElement")
                .valueExpression(ServiceMethod.of1(CommonCreationService::createComponentPort)
                        .aqlSelf(direction))
                .children(this.viewBuilderHelper.newChangeContext()
                    .expression("aql:newElement")
                    .build())
                .build());

        return nodeToolBuilder.build();
    }
}
