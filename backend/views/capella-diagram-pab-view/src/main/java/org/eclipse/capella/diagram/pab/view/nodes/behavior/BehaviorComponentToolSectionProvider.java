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

package org.eclipse.capella.diagram.pab.view.nodes.behavior;

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the Behavior Component section when creation and deployment are both available.
 *
 * @author tbezierslafosse
 */
public class BehaviorComponentToolSectionProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    public NodeToolSection createNodeToolSection(IViewDiagramElementFinder cache) {
        var tools = new BehaviorComponentToolProvider();
        var bothAvailable = ServiceMethod.of0(PAQueryService::canCreatePhysicalBehaviorComponent).aqlSelf()
                + " and self." + ServiceMethod.of0(PAQueryService::canCreateDeployedBehaviorComponent).name() + "()";
        var newTool = tools.createNewBehaviorComponentTool(cache);
        newTool.setPreconditionExpression(bothAvailable);
        var deployTool = tools.createDeployBehaviorComponentTool(cache);
        deployTool.setPreconditionExpression(bothAvailable);
        return this.diagramBuilderHelper.newNodeToolSection()
                .name("Behavior Component")
                .nodeTools(newTool, deployTool)
                .build();
    }
}
