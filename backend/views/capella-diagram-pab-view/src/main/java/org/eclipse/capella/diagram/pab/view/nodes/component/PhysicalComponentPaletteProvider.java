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

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.diagram.NodePalette;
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
        return this.diagramBuilderHelper.newNodePalette()
                .nodeTools(creationTool)
                .build();
    }
}
