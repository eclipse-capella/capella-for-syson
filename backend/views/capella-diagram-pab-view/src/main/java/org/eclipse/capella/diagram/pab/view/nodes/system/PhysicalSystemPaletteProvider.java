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
package org.eclipse.capella.diagram.pab.view.nodes.system;

import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.nodes.NodeDeleteFromDiagramToolProvider;
import org.eclipse.capella.diagram.pab.view.PABDropToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.actor.PhysicalActorToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionToolProvider;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodePalette;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the palette of the root Physical System in PAB.
 *
 * @author tbezierslafosse
 */
public class PhysicalSystemPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    private final ViewBuilders viewBuilderHelper = new ViewBuilders();

    public NodePalette createNodePalette(IViewDiagramElementFinder cache) {
        var creationTool = new PhysicalComponentToolProvider().createNewNodeComponentTool(cache);
        creationTool.setPreconditionExpression(ServiceMethod.of0(PAQueryService::canCreatePhysicalNodeComponent).aqlSelf());
        var actorTool = new PhysicalActorToolProvider().createNewPhysicalActorTool(cache);
        actorTool.setPreconditionExpression(ServiceMethod.of0(PAQueryService::canCreateNodePhysicalActor).aqlSelf());
        return this.diagramBuilderHelper.newNodePalette()
                .dropNodeTool(new PABDropToolProvider().createSystemDropTool(cache))
                .deleteTool(this.diagramBuilderHelper.newDeleteTool()
                        .name("Delete from Model")
                        .preconditionExpression("aql:false")
                        .build())
                .labelEditTool(this.diagramBuilderHelper.newLabelEditTool()
                        .name("Edit")
                        .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                        .body(this.viewBuilderHelper.newChangeContext()
                                .expression(ServiceMethod.of1(DiagramMutationLabelService::directEditNode).aqlSelf("newLabel"))
                                .build())
                        .build())
                .quickAccessTools(new NodeDeleteFromDiagramToolProvider().getDeleteFromDiagramTool())
                .nodeTools(creationTool,
                        new BehaviorComponentToolProvider().createDirectNewBehaviorComponentTool(cache),
                        actorTool,
                        new FunctionToolProvider().createNewFunctionNodeTool(cache))
                .toolSections(new PhysicalComponentToolProvider().createPortToolSection(cache), this.createRelatedElementsToolSection())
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
}
