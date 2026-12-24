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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.DeployedBehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.requirement.RequirementNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABRepresentationDropService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DropNodeTool;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.emf.diagram.ViewDiagramDescriptionConverter;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the drop tools shared by PAB component descriptions and the diagram background.
 *
 * @author tbezierslafosse
 */
public class PABDropToolProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    private final ViewBuilders viewBuilderHelper = new ViewBuilders();

    public DropNodeTool createDiagramDropTool(IViewDiagramElementFinder cache) {
        var nodes = this.getComponentNodes(cache);
        cache.getNodeDescription(RequirementNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        var drop = this.viewBuilderHelper.newChangeContext()
                .expression(ServiceMethod.of3(PABRepresentationDropService::dropIntoDiagram)
                        .aql("droppedElement", CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT,
                                ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE));
        return this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .acceptedNodeTypes(nodes.toArray(NodeDescription[]::new))
                .body(drop.build())
                .build();
    }

    public DropNodeTool createComponentDropTool(IViewDiagramElementFinder cache) {
        var nodes = new ArrayList<NodeDescription>();
        cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        cache.getNodeDescription(DeployedBehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        return this.createNodeDropTool(nodes);
    }

    public DropNodeTool createSystemDropTool(IViewDiagramElementFinder cache) {
        var nodes = this.getComponentNodes(cache);
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        return this.createNodeDropTool(nodes);
    }

    public DropNodeTool createBehaviorDropTool(IViewDiagramElementFinder cache) {
        var nodes = new ArrayList<NodeDescription>();
        cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        cache.getNodeDescription(DeployedBehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        return this.createNodeDropTool(nodes);
    }

    public DropNodeTool createFunctionDropTool(IViewDiagramElementFinder cache) {
        return this.createNodeDropTool(List.of(cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElseThrow()));
    }

    private DropNodeTool createNodeDropTool(List<NodeDescription> nodes) {
        var drop = this.viewBuilderHelper.newChangeContext()
                .expression(ServiceMethod.of5(PABRepresentationDropService::dropIntoComponentFromDiagram)
                        .aql("droppedElement", "targetElement", "targetNode", CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT,
                                ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE));
        return this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .acceptedNodeTypes(nodes.toArray(NodeDescription[]::new))
                .body(drop.build())
                .build();
    }

    private List<NodeDescription> getComponentNodes(IViewDiagramElementFinder cache) {
        var nodes = new ArrayList<NodeDescription>();
        cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodes::add);
        return nodes;
    }
}
