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
package org.eclipse.capella.common.view.diagram.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.collaborative.diagrams.api.IDiagramDescriptionService;
import org.eclipse.sirius.components.collaborative.diagrams.api.IDiagramQueryService;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.core.api.IReadOnlyObjectPredicate;
import org.eclipse.sirius.components.core.api.IRepresentationDescriptionSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.components.NodeIdProvider;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.diagram.services.DiagramQueryCache;
import org.eclipse.syson.diagram.services.DiagramQueryElementService;
import org.eclipse.syson.model.services.ModelMutationElementService;
import org.eclipse.syson.services.NodeDescriptionService;
import org.eclipse.syson.services.api.SiriusWebCoreServices;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.NodeFinder;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * Supplies graphical ancestry to SysON's node-description lookup and inherited view creation.
 *
 * @technical-debt this class should be removed once SysON #2893 is fixed.
 *
 * @author gdaniel
 */
@Service
@Primary
public class CapellaDiagramMutationElementService extends DiagramMutationElementService {

    private final IObjectSearchService objectSearchService;

    private final IRepresentationDescriptionSearchService representationDescriptionSearchService;

    private final NodeIdProvider nodeIdProvider = new NodeIdProvider();

    public CapellaDiagramMutationElementService(SiriusWebCoreServices coreServices, IDiagramDescriptionService diagramDescriptionService,
            IDiagramQueryService diagramQueryService, IReadOnlyObjectPredicate readOnlyObjectPredicate, DiagramQueryElementService diagramQueryElementService,
            ModelMutationElementService modelMutationElementService) {
        super(Objects.requireNonNull(coreServices), Objects.requireNonNull(diagramDescriptionService), Objects.requireNonNull(diagramQueryService),
                Objects.requireNonNull(readOnlyObjectPredicate), Objects.requireNonNull(diagramQueryElementService), Objects.requireNonNull(modelMutationElementService));
        this.objectSearchService = Objects.requireNonNull(coreServices.objectSearchService());
        this.representationDescriptionSearchService = Objects.requireNonNull(coreServices.representationDescriptionSearchService());
    }

    @Override
    public Optional<String> getChildNodeDescriptionIdForRendering(Element element, IEditingContext editingContext, DiagramContext diagramContext, Object parent,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        Optional<String> result = Optional.empty();
        // Preserve SysON's root fallback for incomplete parent requests.
        Object graphicalParent = parent;
        if (parent instanceof ViewCreationRequest request && request.getDescriptionId() == null) {
            graphicalParent = diagramContext.diagram();
        }
        List<Object> ancestors = this.getAncestors(graphicalParent, editingContext, diagramContext);
        if (!ancestors.isEmpty()) {
            // Override the service so calls to getChildNodeDescriptionsForRendering delegates to the implementation with the correct ancestors.
            NodeDescriptionService nodeDescriptionService = new NodeDescriptionService(this.objectSearchService, Collections.singletonMap(DiagramQueryCache.VARIABLE_NAME, null)) {
                @Override
                public boolean canNodeDescriptionRenderElement(NodeDescription description, Element candidate, Object owner, IEditingContext currentEditingContext,
                        DiagramContext currentDiagramContext) {
                    return super.canNodeDescriptionRenderElement(description, candidate, owner, currentEditingContext, currentDiagramContext, ancestors);
                }
            };
            Object owner = ancestors.getFirst();
            List<NodeDescription> candidates;
            if (graphicalParent instanceof Node node) {
                candidates = convertedNodes.values().stream()
                        .filter(description -> Objects.equals(description.getId(), node.getDescriptionId()))
                        .findFirst()
                        .map(description -> nodeDescriptionService.getChildNodeDescriptionsForRendering(element, owner, List.of(description), convertedNodes, editingContext, diagramContext))
                        .orElse(List.of());
            } else if (graphicalParent instanceof ViewCreationRequest request) {
                candidates = convertedNodes.values().stream()
                        .filter(description -> Objects.equals(description.getId(), request.getDescriptionId()))
                        .findFirst()
                        .map(description -> nodeDescriptionService.getChildNodeDescriptionsForRendering(element, owner, List.of(description), convertedNodes, editingContext, diagramContext))
                        .orElse(List.of());
            } else {
                candidates = this.representationDescriptionSearchService.findById(editingContext, diagramContext.diagram().getDescriptionId())
                        .filter(org.eclipse.sirius.components.diagrams.description.DiagramDescription.class::isInstance)
                        .map(org.eclipse.sirius.components.diagrams.description.DiagramDescription.class::cast)
                        .map(org.eclipse.sirius.components.diagrams.description.DiagramDescription::getNodeDescriptions)
                        .orElse(List.of())
                        .stream()
                        .filter(description -> nodeDescriptionService.canNodeDescriptionRenderElement(description, element, owner, editingContext, diagramContext))
                        .toList();
            }
            result = candidates.stream()
                    .map(NodeDescription::getId)
                    .findFirst();
        }
        return result;
    }

    private List<Object> getAncestors(Object graphicalParent, IEditingContext editingContext, DiagramContext diagramContext) {
        // Get all the ancestors starting from the provided graphicalParent, including pending ViewCreationRequest, which are required when a view creation relocates other nodes.
        // In this case the relocation algorithm looks for all the nodes that can be displayed in the element that will be created, so the ancestors need to take it into account.
        List<Object> ancestors = new ArrayList<>();
        Set<Object> visitedParents = new HashSet<>();
        NodeFinder nodeFinder = new NodeFinder(diagramContext.diagram());
        Object current = graphicalParent;
        while (current instanceof Node || current instanceof ViewCreationRequest) {
            Object previous = current;
            Optional<Object> ancestor;
            if (current instanceof Node node) {
                ancestor = this.objectSearchService.getObject(editingContext, node.getTargetObjectId());
                current = nodeFinder.getParent(node);
            } else {
                ViewCreationRequest request = (ViewCreationRequest) current;
                ancestor = this.objectSearchService.getObject(editingContext, request.getTargetObjectId());
                current = this.findRequestParent(request, diagramContext, nodeFinder).orElse(null);
            }
            if (ancestor.isEmpty() || current == null || !visitedParents.add(previous)) {
                return List.of();
            }
            ancestors.add(ancestor.get());
        }
        Object diagramTarget = this.objectSearchService.getObject(editingContext, diagramContext.diagram().getTargetObjectId()).orElse(null);
        if (diagramTarget != null) {
            ancestors.add(diagramTarget);
        } else {
            ancestors.clear();
        }
        return ancestors;
    }

    private Optional<Object> findRequestParent(ViewCreationRequest request, DiagramContext diagramContext, NodeFinder nodeFinder) {
        String parentId = request.getParentElementId();
        Optional<Object> result;
        if (Objects.equals(parentId, diagramContext.diagram().getId())) {
            result = Optional.of(diagramContext.diagram());
        } else {
            result = nodeFinder.getOneNodeMatching(node -> Objects.equals(parentId, node.getId()))
                    .map(Object.class::cast)
                    .or(() -> diagramContext.viewCreationRequests().stream()
                            .filter(candidate -> Objects.equals(parentId, this.nodeIdProvider.getNodeId(candidate.getParentElementId(), candidate.getDescriptionId(),
                                    candidate.getContainmentKind(), candidate.getTargetObjectId())))
                            .findFirst()
                            .map(Object.class::cast));
        }
        return result;
    }
}
