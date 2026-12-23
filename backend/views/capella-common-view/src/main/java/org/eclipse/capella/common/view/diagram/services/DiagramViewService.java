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
 * Generic diagram view movement and displayed subtree reconstruction.
 *
 * @author gdaniel
 */
@Service
public class DiagramViewService implements IDiagramViewService {

    private final IIdentityService identityService;

    private final DiagramMutationElementService diagramMutationElementService;

    public DiagramViewService(IIdentityService identityService, DiagramMutationElementService diagramMutationElementService) {
        this.identityService = Objects.requireNonNull(identityService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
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
