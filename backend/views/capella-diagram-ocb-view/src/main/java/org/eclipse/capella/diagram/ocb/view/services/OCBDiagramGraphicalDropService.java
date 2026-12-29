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
package org.eclipse.capella.diagram.ocb.view.services;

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
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;

/**
 * Handles graphical drops in OCB diagrams.
 *
 * @author gdaniel
 */
public class OCBDiagramGraphicalDropService {

    private final IDiagramViewService diagramViewService;

    private final ISysMLMoveElementService moveService;

    private final CommonQueryService commonQueryService;

    public OCBDiagramGraphicalDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
    }

    public Element dropIntoComponent(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isComponent(targetElement) && this.commonQueryService.isComponent(droppedElement)) {
            this.moveService.moveSemanticElement(droppedElement, targetElement);
            this.diagramViewService.moveView(droppedElement, droppedNode, targetNode, editingContext, diagramContext, convertedNodes);
        }
        return droppedElement;
    }

    public Element dropIntoDiagram(Element droppedElement, Node droppedNode, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isComponent(droppedElement)) {
            Optional<Package> optionalStructurePackage = this.commonQueryService.getStructurePackage(droppedElement);
            if (optionalStructurePackage.isPresent()) {
                this.moveService.moveSemanticElement(droppedElement, optionalStructurePackage.get());
                this.diagramViewService.moveView(droppedElement, droppedNode, targetNode, editingContext, diagramContext, convertedNodes);
            }
        }
        return droppedElement;
    }
}
