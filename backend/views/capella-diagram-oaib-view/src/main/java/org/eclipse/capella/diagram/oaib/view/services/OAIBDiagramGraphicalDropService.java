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
package org.eclipse.capella.diagram.oaib.view.services;

import java.util.Map;
import java.util.Objects;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;

/**
 * Handles graphical drops in OAIB diagrams.
 *
 * @author gdaniel
 */
public class OAIBDiagramGraphicalDropService {

    private final IDiagramViewService diagramViewService;

    private final ISysMLMoveElementService moveService;

    private final CommonQueryService commonQueryService;

    public OAIBDiagramGraphicalDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
    }

    public ActionUsage dropIntoActivity(ActionUsage droppedActivity, Node droppedNode, ActionUsage targetActivity, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (droppedActivity != targetActivity
                && this.commonQueryService.getFunctionsPackage(droppedActivity).flatMap(this.commonQueryService::getRootFunction).filter(droppedActivity::equals).isEmpty()) {
            Element previousOwner = droppedActivity.getOwner();
            if (previousOwner == targetActivity || this.moveService.moveSemanticElement(droppedActivity, targetActivity).isSuccess()) {
                if (!this.diagramViewService.moveView(droppedActivity, droppedNode, targetNode, editingContext, diagramContext, convertedNodes) && previousOwner != targetActivity) {
                    this.moveService.moveSemanticElement(droppedActivity, previousOwner);
                }
            }
        }
        return droppedActivity;
    }
}
