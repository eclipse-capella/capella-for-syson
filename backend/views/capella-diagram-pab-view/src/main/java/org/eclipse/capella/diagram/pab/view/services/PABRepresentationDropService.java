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

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.capella.common.view.diagram.services.DiagramRepresentationDropService;
import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.util.NodeFinder;

/**
 * Handles Explorer drops in PAB diagrams.
 *
 * @technical-debt This service should be removed as part of #552
 *
 * @author tbezierslafosse
 */
public class PABRepresentationDropService {

    private final IObjectSearchService objectSearchService;

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final IDiagramViewService diagramViewService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final DiagramRepresentationDropService diagramRepresentationDropService;

    public PABRepresentationDropService(IObjectSearchService objectSearchService, DiagramRepresentationDropService diagramRepresentationDropService,
            IDiagramViewService diagramViewService, DiagramMutationElementService diagramMutationElementService) {
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.diagramRepresentationDropService = Objects.requireNonNull(diagramRepresentationDropService);
    }

    /**
     * Reveals Physical Components, Actors, and Functions without changing containment, deployment, or allocation.
     * Component placement follows displayed placement ancestors; Functions use an existing parent or allocating component view.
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
        if (droppedElement instanceof ActionUsage function && this.commonQueryService.isFunction(function)
                && this.diagramViewService.findView(function, diagramContext).isEmpty()) {
            // #552: This Explorer path reveals an absent view through creation, not the existing-node move API.
            this.commonQueryService.getParentFunction(function)
                    .flatMap(parent -> this.diagramViewService.findView(parent, diagramContext))
                    .or(() -> this.paQueryService.getPhysicalFunctionAllocatingComponent(function)
                            .flatMap(component -> this.diagramViewService.findView(component, diagramContext)))
                    .ifPresent(parentView -> this.diagramMutationElementService.createView(function, editingContext, diagramContext, parentView, convertedNodes));
        } else if (droppedElement instanceof PartUsage component && this.paQueryService.isPhysicalComponent(component)) {
            this.revealComponent(component, editingContext, diagramContext, convertedNodes);
        }
        return droppedElement;
    }

    private void revealComponent(PartUsage component, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.diagramViewService.findView(component, diagramContext).isPresent()) {
            return;
        }

        var parentView = this.getPossibleParents(component).stream()
                .flatMap(parent -> this.diagramViewService.findView(parent, diagramContext).stream())
                .findFirst().orElse(diagramContext.diagram());
        var children = this.getDisplayedChildComponents(component, editingContext, diagramContext);
        this.diagramRepresentationDropService.revealParentView(component, children, parentView, editingContext, diagramContext, convertedNodes);
    }

    private List<PartUsage> getPossibleParents(PartUsage component) {
        if (this.commonQueryService.isBehaviorComponent(component)) {
            var host = this.paQueryService.getDeployingHost(component);
            if (host.isPresent()) {
                // A deployed Behavior stays on the diagram background until its host is visible.
                return List.of(host.get());
            }
        }
        return this.paQueryService.getComponentAncestorsPA(component);
    }

    private List<PartUsage> getDisplayedChildComponents(PartUsage parent, IEditingContext editingContext, DiagramContext diagramContext) {
        var nodes = new NodeFinder(diagramContext.diagram()).getAllNodesMatching(node -> true);
        var displayedIds = nodes.stream().map(Node::getTargetObjectId);
        var pendingIds = diagramContext.viewCreationRequests().stream().map(ViewCreationRequest::getTargetObjectId);
        return Stream.concat(displayedIds, pendingIds).distinct()
                .flatMap(id -> this.objectSearchService.getObject(editingContext, id).stream())
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(component -> this.shouldReparent(component, parent, diagramContext))
                .toList();
    }

    private boolean shouldReparent(PartUsage component, PartUsage newParent, DiagramContext diagramContext) {
        return this.getPossibleParents(component).stream()
                // Stop at the first visible ancestor because it already contains the component view.
                .takeWhile(ancestor -> this.diagramViewService.findView(ancestor, diagramContext).isEmpty())
                .anyMatch(newParent::equals);
    }
}
