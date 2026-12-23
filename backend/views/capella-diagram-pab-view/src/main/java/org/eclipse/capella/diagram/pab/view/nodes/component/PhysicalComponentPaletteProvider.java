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


package org.eclipse.capella.diagram.pab.view.nodes.component;

import java.util.List;

import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.nodes.NodeDeleteFromDiagramToolProvider;
import org.eclipse.capella.diagram.pab.view.PABDropToolProvider;
import org.eclipse.capella.diagram.pab.view.edges.componentexchange.ComponentExchangeToolProvider;
import org.eclipse.capella.diagram.pab.view.edges.physicallink.PhysicalLinkToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.actor.PhysicalActorToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentToolSectionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionToolProvider;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.sirius.components.view.diagram.NodePalette;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the palette of Node Physical Components in PAB.
 *
 * @author tbezierslafosse
 */
public class PhysicalComponentPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    public NodePalette createNodePalette(IViewDiagramElementFinder cache) {
        var creationTool = new PhysicalComponentToolProvider().createNewNodeComponentTool(cache);
        creationTool.setPreconditionExpression(ServiceMethod.of0(PAQueryService::canCreatePhysicalNodeComponent).aqlSelf());
        var actorTool = new PhysicalActorToolProvider().createNewPhysicalActorTool(cache);
        actorTool.setPreconditionExpression(ServiceMethod.of0(PAQueryService::canCreateNodePhysicalActor).aqlSelf());
        var viewBuilder = new ViewBuilders();
        return this.diagramBuilderHelper.newNodePalette()
                .dropNodeTool(new PABDropToolProvider().createComponentDropTool(cache))
                .deleteTool(this.diagramBuilderHelper.newDeleteTool().name("Delete from Model")
                        .preconditionExpression("aql:not self.isRootSystem()")
                        .body(viewBuilder.newChangeContext().expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf()).build()).build())
                .labelEditTool(this.diagramBuilderHelper.newLabelEditTool().name("Edit")
                        .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                        .body(viewBuilder.newChangeContext().expression(ServiceMethod.of1(DiagramMutationLabelService::directEditNode).aqlSelf("newLabel")).build()).build())
                .quickAccessTools(new NodeDeleteFromDiagramToolProvider().getDeleteFromDiagramTool())
                .nodeTools(creationTool, actorTool,
                        new FunctionToolProvider().createNewFunctionNodeTool(cache),
                        new BehaviorComponentToolProvider().createDirectNewBehaviorComponentTool(cache),
                        new BehaviorComponentToolProvider().createDirectDeployBehaviorComponentTool(cache))
                .toolSections(new PhysicalComponentToolProvider().createPortToolSection(cache),
                        new BehaviorComponentToolSectionProvider().createNodeToolSection(cache), this.createRelatedElementsToolSection())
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
        return List.of(new ComponentExchangeToolProvider().createNewComponentExchangeTool(cache), new PhysicalLinkToolProvider().createNewPhysicalLinkTool(cache));
    }

}
