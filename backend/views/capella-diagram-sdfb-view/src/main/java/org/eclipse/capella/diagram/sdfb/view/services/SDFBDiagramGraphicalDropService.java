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
package org.eclipse.capella.diagram.sdfb.view.services;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.NodeFinder;

/**
 * Handles graphical drops in SDFB diagrams.
 *
 * @author gdaniel
 */
public class SDFBDiagramGraphicalDropService {

    private final IDiagramViewService diagramViewService;

    private final ISysMLMoveElementService moveService;

    private final CommonQueryService commonQueryService;

    public SDFBDiagramGraphicalDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
    }

    public ActionUsage dropIntoFunction(ActionUsage droppedFunction, Node droppedNode, ActionUsage targetFunction, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (droppedFunction != targetFunction
                && this.commonQueryService.getFunctionsPackage(droppedFunction).flatMap(this.commonQueryService::getRootFunction).filter(droppedFunction::equals).isEmpty()) {
            Element previousOwner = droppedFunction.getOwner();
            if (previousOwner == targetFunction || this.moveService.moveSemanticElement(droppedFunction, targetFunction).isSuccess()) {
                // Moving a function to the background should move it to the root function of the diagram if it is visible.
                Object targetView = Optional.<Object>ofNullable(targetNode)
                        .or(() -> this.findView(diagramContext, diagramContext.diagram().getTargetObjectId()))
                        .orElse(diagramContext.diagram());
                if (!this.diagramViewService.moveView(droppedFunction, droppedNode, targetView, editingContext, diagramContext, convertedNodes) && previousOwner != targetFunction) {
                    this.moveService.moveSemanticElement(droppedFunction, previousOwner);
                }
            }
        }
        return droppedFunction;
    }

    private Optional<Object> findView(DiagramContext diagramContext, String targetObjectId) {
        return new NodeFinder(diagramContext.diagram()).getOneNodeMatching(node -> targetObjectId.equals(node.getTargetObjectId()))
                .<Object>map(node -> node)
                .or(() -> diagramContext.viewCreationRequests().stream()
                        .filter(viewCreationRequest -> targetObjectId.equals(viewCreationRequest.getTargetObjectId()))
                        .findFirst());
    }
}
