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

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.eclipse.capella.common.view.diagram.services.DiagramRepresentationDropService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;

/**
 * Service for Dropping elements to PAB diagrams.
 *
 * @author tbezierslafosse
 */
public class PABRepresentationDropService {

    private final IObjectSearchService objectSearchService;

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final DiagramRepresentationDropService diagramRepresentationDropService;

    public PABRepresentationDropService(IObjectSearchService objectSearchService, DiagramRepresentationDropService diagramRepresentationDropService) {
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.diagramRepresentationDropService = Objects.requireNonNull(diagramRepresentationDropService);
    }

    /**
     * Reveals the root Physical System on the diagram background and reparents its displayed components according to
     * physical placement rules, without changing the semantic model. Ignores node targets, non-root elements, and roots already displayed.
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
        if (!isDiagramBackground || !this.commonQueryService.isRootSystem(droppedElement)
                || this.diagramRepresentationDropService.findView(droppedElement, diagramContext).isPresent()) {
            return droppedElement;
        }
        var components = this.getDisplayedComponents((PartUsage) droppedElement, editingContext, diagramContext);
        this.diagramRepresentationDropService.revealParentView(droppedElement, components, selectedNode, editingContext, diagramContext, convertedNodes);
        return droppedElement;
    }

    private List<PartUsage> getDisplayedComponents(PartUsage system, IEditingContext editingContext, DiagramContext diagramContext) {
        return diagramContext.diagram().getNodes().stream()
                .map(node -> this.objectSearchService.getObject(editingContext, node.getTargetObjectId()).orElse(null))
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(component -> this.hasPlacementAncestor(component, system))
                .toList();
    }

    /**
     * Checks whether the component's placement chain reaches the given System, including the component itself.
     * A deploying host takes precedence over semantic containment. Stops if the chain ends or contains a cycle.
     *
     * @param component
     *         the component whose graphical placement is checked
     * @param system
     *         the root Physical System being revealed
     * @return whether the component belongs under the System according to placement rules
     */
    private boolean hasPlacementAncestor(PartUsage component, PartUsage system) {
        Set<PartUsage> visited = new HashSet<>();
        PartUsage current = component;
        while (current != null && visited.add(current)) {
            if (current == system) {
                return true;
            }
            var componentToPlace = current;
            current = this.paQueryService.getDeployingHost(componentToPlace)
                    .or(() -> this.commonQueryService.getParentComponent(componentToPlace))
                    .orElse(null);
        }
        return false;
    }
}
