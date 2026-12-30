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

package org.eclipse.capella.diagram.pab.view.services;

import java.util.Map;
import java.util.Objects;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.sysml.Element;

/**
 * Handles Explorer drops in PAB diagrams.
 *
 * @technical-debt This service should be removed as part of #552
 *
 * @author tbezierslafosse
 */
public class PABRepresentationDropService {

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final IDiagramViewService diagramViewService;

    public PABRepresentationDropService(IDiagramViewService diagramViewService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
    }

    /**
     * Reveals Physical Components, Actors, and Functions without changing containment, deployment, or allocation.
     * <p>
     * Placement and relocation follow the diagram descriptions and their ancestry-aware semantic candidates.
     * </p>
     *
     * @param droppedElement
     *         the semantic element dragged from the explorer
     * @param selectedNode
     *         the graphical drop target, or {@code null} for the diagram background
     * @param editingContext
     *         the current editing context
     * @param diagramContext
     *         the target diagram context
     * @param convertedNodes
     *         the mapping from view node descriptions to runtime node descriptions
     * @return the dropped element, including when the drop is ignored
     */
    public Element dropIntoDiagramFromExplorer(Element droppedElement, Object selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var isDiagramBackground = !(selectedNode instanceof Node) && !(selectedNode instanceof ViewCreationRequest);
        if (!isDiagramBackground || this.paQueryService.getPhysicalStructurePackage(droppedElement).isEmpty()) {
            return droppedElement;
        }
        if ((this.commonQueryService.isFunction(droppedElement) || this.paQueryService.isPhysicalComponent(droppedElement))
                && this.diagramViewService.findView(droppedElement, diagramContext).isEmpty()) {
            this.diagramViewService.resolveParentView(droppedElement, editingContext, diagramContext, convertedNodes)
                    .ifPresent(parent -> this.diagramViewService.createView(droppedElement, parent, editingContext, diagramContext, convertedNodes));
        }
        return droppedElement;
    }

}
