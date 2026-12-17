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
package org.eclipse.capella.diagram.oaib.view.nodes.activity;

import org.eclipse.capella.diagram.oaib.view.services.OAIBDiagramService;
import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the creation tool for Operational Activities in OAIB diagrams.
 *
 * @author tbezierslafosse
 */
public class OperationalActivityToolProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper;

    public OperationalActivityToolProvider() {
        this.viewBuilderHelper = new ViewBuilders();
        this.diagramBuilderHelper = new DiagramBuilders();
    }

    public NodeTool createNewOperationalActivityNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name("New Operational Activity")
                .iconURLsExpression("/icons/full/obj16/OperationalActivity.svg");
        cache.getNodeDescription(OperationalActivityNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> nodeToolBuilder.body(
                this.viewBuilderHelper.newLet()
                        .variableName("newElement")
                        .valueExpression(ServiceMethod.of0(OAMutationService::createOperationalActivityOA).aqlSelf())
                        .children(this.viewBuilderHelper.newChangeContext()
                            .expression("aql:newElement")
                            .children(this.diagramBuilderHelper.newCreateView()
                                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                                    .elementDescription(nodeDescription)
                                    .parentViewExpression(ServiceMethod.of2(OAIBDiagramService::getOperationalActivityGraphicalParent)
                                            .aqlSelf("selectedNode", DiagramContext.DIAGRAM_CONTEXT))
                                    .semanticElementExpression(AQLConstants.AQL_SELF)
                                    .variableName("newInstanceView")
                                    .build())
                            .build())
                        .build()));
        return nodeToolBuilder.build();
    }
}
