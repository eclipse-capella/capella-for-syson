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

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.ViewDeletionRequest;
import org.eclipse.sirius.components.diagrams.components.NodeContainmentKind;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.NodeFinder;
import org.springframework.stereotype.Service;

/**
 * Generic diagram view placement, creation, movement, and displayed subtree reconstruction.
 *
 * @author gdaniel
 */
@Service
public class DiagramViewService implements IDiagramViewService {

    private final IIdentityService identityService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final IObjectSearchService objectSearchService;

    public DiagramViewService(IIdentityService identityService, DiagramMutationElementService diagramMutationElementService, IObjectSearchService objectSearchService) {
        this.identityService = Objects.requireNonNull(identityService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
    }

    @Override
    public Optional<Object> resolveParentView(Element element, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        NodeFinder nodeFinder = new NodeFinder(diagramContext.diagram());
        String elementId = this.identityService.getId(element);
        // NodeFinder visits parents first: reverse the matches to prefer their compatible descendants.
        // We also exclude nodes in view subtrees, since they would produce a rendering loop.
        Optional<Object> result = nodeFinder.getAllNodesMatching(node -> !this.isInSubtreeViews(node, elementId, nodeFinder)
                        && this.diagramMutationElementService.getChildNodeDescriptionIdForRendering(element, editingContext, diagramContext, node, convertedNodes).isPresent())
                .reversed()
                .stream()
                .findFirst()
                .map(Object.class::cast);
        if (result.isEmpty() && this.diagramMutationElementService.getChildNodeDescriptionIdForRendering(element, editingContext, diagramContext, diagramContext.diagram(), convertedNodes)
                .isPresent()) {
            // The element can be displayed on the diagram.
            result = Optional.of(diagramContext.diagram());
        }
        return result;
    }

    @Override
    public Optional<Object> createView(Element element, Object graphicalParent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        String elementId = this.identityService.getId(element);
        Optional<Node> existingNode = new NodeFinder(diagramContext.diagram()).getOneNodeMatching(node -> !node.isBorderNode() && elementId.equals(node.getTargetObjectId()));
        Optional<Object> result = Optional.empty();
        if (existingNode.isPresent()) {
            if (this.moveView(element, existingNode.get(), graphicalParent, editingContext, diagramContext, convertedNodes)) {
                result = this.findView(element, diagramContext);
            }
        } else {
            result = Optional.ofNullable(this.diagramMutationElementService.createView(element, editingContext, diagramContext, graphicalParent, convertedNodes));
        }
        if (result.isPresent()) {
            this.relocateDisplayedChildren(element, result.get(), editingContext, diagramContext, convertedNodes);
        }
        return result;
    }

    private void relocateDisplayedChildren(Element element, Object parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        NodeFinder nodeFinder = new NodeFinder(diagramContext.diagram());
        String elementId = this.identityService.getId(element);
        // Get all the nodes that could be moved in parentView.
        List<Node> displayedCandidates = nodeFinder.getAllNodesMatching(node -> {
            boolean result = false;
            if (!node.isBorderNode() && !this.isInSubtreeViews(node, elementId, nodeFinder)) {
                Optional<Element> candidate = this.objectSearchService.getObject(editingContext, node.getTargetObjectId())
                        .filter(Element.class::isInstance)
                        .map(Element.class::cast);
                if (candidate.isPresent()) {
                    result = this.diagramMutationElementService.getChildNodeDescriptionIdForRendering(candidate.get(), editingContext, diagramContext, parentView, convertedNodes).isPresent();
                }
            }
            return result;
        });
        for (Node candidateNode : displayedCandidates) {
            // Skip nodes nested inside another candidate, since they will be moved when the ancestor candidate is moved.
            boolean hasDisplayedAncestor = displayedCandidates.stream()
                    .anyMatch(otherNode -> otherNode != candidateNode && this.isInSubtreeViews(candidateNode, otherNode.getTargetObjectId(), nodeFinder));
            Optional<Element> candidate = this.objectSearchService.getObject(editingContext, candidateNode.getTargetObjectId())
                    .filter(Element.class::isInstance)
                    .map(Element.class::cast);
            if (!hasDisplayedAncestor && candidate.isPresent()) {
                Object currentParent = nodeFinder.getParent(candidateNode);
                // Do not move views that are already displayed in a closer parent.
                boolean hasCloserParent = currentParent instanceof Node parentNode
                        && this.diagramMutationElementService.getChildNodeDescriptionIdForRendering(candidate.get(), editingContext, diagramContext, parentNode, convertedNodes).isPresent()
                        && this.diagramMutationElementService.getChildNodeDescriptionIdForRendering(element, editingContext, diagramContext, parentNode, convertedNodes).isEmpty();
                if (!hasCloserParent) {
                    this.moveView(candidate.get(), candidateNode, parentView, editingContext, diagramContext, convertedNodes);
                }
            }
        }
    }

    /**
     * Tests whether {@code node} is in the hierarchy of a view representing {@code ancestorTargetObjectId}.
     * <p>
     * This method returns {@code true} if {@code node} itself represents {@code ancestorTargetObjectId}.
     *
     * @param node
     *         the node whose displayed subtree membership is tested
     * @param ancestorTargetObjectId
     *         the semantic target object ID identifying the root of the displayed subtree
     * @param nodeFinder
     *         the finder used to navigate rendered parents in the current diagram
     * @return {@code true} if the node or a rendered ancestor represents the target object, {@code false} otherwise
     */
    private boolean isInSubtreeViews(Node node, String ancestorTargetObjectId, NodeFinder nodeFinder) {
        Object current = node;
        while (current instanceof Node currentNode) {
            if (ancestorTargetObjectId.equals(currentNode.getTargetObjectId())) {
                return true;
            }
            current = nodeFinder.getParent(currentNode);
        }
        return false;
    }

    @Override
    public boolean moveView(Element element, Node sourceNode, Object targetView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        boolean result = false;
        if (sourceNode != null) {
            NodeFinder nodeFinder = new NodeFinder(diagramContext.diagram());
            if (this.getViewId(targetView, diagramContext).equals(this.getViewId(nodeFinder.getParent(sourceNode), diagramContext))) {
                // The source node is already in the target, we don't do anything and consider the move a success.
                result = true;
            } else {
                ViewCreationRequest createdView = this.diagramMutationElementService.createView(element, editingContext, diagramContext, targetView, convertedNodes);
                result = createdView != null;
                if (result) {
                    // The new view was correctly created, move the nested views and remove the original one.
                    this.recreateSubtreeViews(sourceNode, this.getViewId(createdView, diagramContext), nodeFinder, diagramContext);
                    diagramContext.viewDeletionRequests().add(ViewDeletionRequest.newViewDeletionRequest().elementId(sourceNode.getId()).build());
                }
            }
        }
        return result;
    }

    private void recreateSubtreeViews(Node previousNode, String parentViewId, NodeFinder finder, DiagramContext diagramContext) {
        Set<String> existingNodeIds = new HashSet<>(finder.getAllNodesMatching(node -> true).stream().map(Node::getId).toList());
        diagramContext.viewCreationRequests().stream().map(request -> this.getViewId(request, diagramContext)).forEach(existingNodeIds::add);
        this.addRecursiveViewCreationRequestsForSubtree(previousNode, parentViewId, diagramContext, existingNodeIds);
    }

    @Override
    public Optional<Object> findView(Element element, DiagramContext diagramContext) {
        String elementId = this.identityService.getId(element);
        return diagramContext.viewCreationRequests().stream()
                .filter(request -> elementId.equals(request.getTargetObjectId())).findFirst().map(Object.class::cast)
                .or(() -> new NodeFinder(diagramContext.diagram())
                        .getOneNodeMatching(node -> elementId.equals(node.getTargetObjectId())
                                && diagramContext.viewDeletionRequests().stream().noneMatch(request -> request.getElementId().equals(node.getId())))
                        .map(Object.class::cast));
    }

    @Override
    public String getViewId(Object view, DiagramContext diagramContext) {
        // SysON implementation doesn't work with view creation requests for border nodes: we'll need to update this method if we want to support them (e.g. if we have unsynchronized border nodes).
        return this.diagramMutationElementService.getParentElementId(view, diagramContext);
    }

    @Override
    public void addRecursiveViewCreationRequestsForSubtree(Node sourceNode, String newParentElementId, DiagramContext diagramContext, Set<String> alreadyCreatedNodeIds) {
        // @technical-debt Make this method private once #552 is completed.
        // Replay child and border descendants exactly as currently visible under the source node.
        this.addViewCreationRequestsForNodes(sourceNode.getChildNodes(), NodeContainmentKind.CHILD_NODE, newParentElementId, diagramContext, alreadyCreatedNodeIds);
        this.addViewCreationRequestsForNodes(sourceNode.getBorderNodes(), NodeContainmentKind.BORDER_NODE, newParentElementId, diagramContext, alreadyCreatedNodeIds);
    }

    private void addViewCreationRequestsForNodes(List<Node> sourceNodes, NodeContainmentKind containmentKind, String parentElementId, DiagramContext diagramContext,
            Set<String> alreadyCreatedNodeIds) {
        for (Node sourceNode : sourceNodes) {
            ViewCreationRequest creationRequest = ViewCreationRequest.newViewCreationRequest()
                    .parentElementId(parentElementId)
                    // Assumes descendant descriptions remain valid after moving; resolve them when a supported move crosses mappings.
                    .descriptionId(sourceNode.getDescriptionId())
                    .targetObjectId(sourceNode.getTargetObjectId())
                    .containmentKind(containmentKind)
                    .build();
            String createdNodeId = this.getViewId(creationRequest, diagramContext);
            if (alreadyCreatedNodeIds.add(createdNodeId)) {
                // Queue creation once per computed node id, then recurse into its descendants.
                diagramContext.viewCreationRequests().add(creationRequest);
                this.addRecursiveViewCreationRequestsForSubtree(sourceNode, createdNodeId, diagramContext, alreadyCreatedNodeIds);
            }
        }
    }
}
