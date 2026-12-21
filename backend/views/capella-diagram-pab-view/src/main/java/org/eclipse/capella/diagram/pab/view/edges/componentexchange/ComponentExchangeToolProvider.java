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
package org.eclipse.capella.diagram.pab.view.edges.componentexchange;

import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.DeployedBehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortNodeDescriptionProvider;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.sirius.components.diagrams.description.EdgeDescription;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provide tools to create component exchanges in PAB.
 *
 * @author tbezierslafosse
 */
public class ComponentExchangeToolProvider {

    protected final ViewBuilders viewBuilderHelper;

    private final DiagramBuilders diagramBuilderHelper;

    public ComponentExchangeToolProvider() {
        this.viewBuilderHelper = new ViewBuilders();
        this.diagramBuilderHelper = new DiagramBuilders();
    }

    public EdgeTool createNewComponentExchangeTool(IViewDiagramElementFinder cache) {
        var targetPortDescription = cache.getNodeDescription(ComponentPortNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElse(null);
        var behaviorNodeDescription = cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElse(null);
        var physicalComponentDescription = cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElse(null);
        var deployedDescription = cache.getNodeDescription(DeployedBehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElse(null);
        return this.diagramBuilderHelper.newEdgeTool()
                .name("New Component Exchange")
                .preconditionExpression(ServiceMethod.of1(PAQueryService::canCreateComponentExchangePA)
                        .aql(EdgeDescription.SEMANTIC_EDGE_SOURCE, EdgeDescription.SEMANTIC_EDGE_TARGET))
                .targetElementDescriptions(targetPortDescription, behaviorNodeDescription, physicalComponentDescription, deployedDescription)
                .iconURLsExpression("/icons/full/obj16/ComponentExchange.svg")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of1(PAMutationService::createComponentExchangePA)
                                .aql(EdgeDescription.SEMANTIC_EDGE_SOURCE, EdgeDescription.SEMANTIC_EDGE_TARGET))
                        .build())
                .build();
    }
}
