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

import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortToolProvider;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides tools to create Node Physical Components in PAB.
 *
 * @author tbezierslafosse
 */
public class PhysicalComponentToolProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    private final ViewBuilders viewBuilderHelper = new ViewBuilders();

    public NodeToolSection createPortToolSection(IViewDiagramElementFinder cache) {
        var tools = new ComponentPortToolProvider();
        return this.diagramBuilderHelper.newNodeToolSection()
                .name("Ports")
                .nodeTools(tools.createNewInputComponentPortNodeTool(cache), tools.createNewOutputComponentPortNodeTool(cache),
                        tools.createNewInOutComponentPortNodeTool(cache), tools.createNewPhysicalPortNodeTool(cache))
                .build();
    }

    public NodeTool createNewNodeComponentTool(IViewDiagramElementFinder cache) {
        var nodeDescription = cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElseThrow();
        return this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name("New Physical Component")
                .iconURLsExpression("/icons/full/obj16/PhysicalNodeComponent.svg")
                .body(this.viewBuilderHelper.newLet()
                        .variableName("newElement")
                        .valueExpression(ServiceMethod.of0(PAMutationService::createNodePhysicalComponentPA).aqlSelf())
                        .children(this.viewBuilderHelper.newChangeContext()
                            .expression("aql:newElement")
                            .children(this.diagramBuilderHelper.newCreateView()
                                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                                    .elementDescription(nodeDescription)
                                    .parentViewExpression("aql:selectedNode")
                                    .semanticElementExpression(AQLConstants.AQL_SELF)
                                    .variableName("newInstanceView")
                                    .build())
                            .build())
                        .build())
                .build();
    }

}
