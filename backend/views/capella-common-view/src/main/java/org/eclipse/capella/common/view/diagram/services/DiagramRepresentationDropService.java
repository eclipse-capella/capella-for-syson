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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.model.transverse.services.CommonViewCreationRequestSubtreeService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.ViewDeletionRequest;
import org.eclipse.sirius.components.diagrams.components.NodeIdProvider;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.util.NodeFinder;
import org.springframework.stereotype.Service;

/**
 * Shared diagram drop services.
 *
 * @technical-debt this service should be reworked as part of #552.
 *
 * @author gdaniel
 */
@Service
public class DiagramRepresentationDropService {

    private final DiagramMutationElementService diagramMutationElementService;

    private final ISysMLMoveElementService moveService;

    private final CommonQueryService commonQueryService;

    private final IIdentityService identityService;

    private final IObjectSearchService objectSearchService;

    private final CommonDeletionService commonDeletionService;

    private final CommonUpdateService commonUpdateService;

    private final CommonViewCreationRequestSubtreeService commonViewCreationRequestSubtreeService;

    public DiagramRepresentationDropService(IIdentityService identityService, ISysMLMoveElementService moveService, DiagramMutationElementService diagramMutationElementService,
            IObjectSearchService objectSearchService) {
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
        this.identityService = Objects.requireNonNull(identityService);
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.commonDeletionService = new CommonDeletionService();
        this.commonUpdateService = new CommonUpdateService();
        this.commonViewCreationRequestSubtreeService = new CommonViewCreationRequestSubtreeService();
    }

    public Element dropFunctionIntoComponentFromDiagram(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)
                && this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isEmpty()
                && this.commonQueryService.isComponent(targetElement)
                && this.commonQueryService.getArcadiaPerspective(droppedElement).equals(this.commonQueryService.getArcadiaPerspective(targetElement))) {
            this.dropFunctionIntoComponent((ActionUsage) droppedElement, droppedNode, (PartUsage) targetElement, targetNode, editingContext, diagramContext, convertedNodes);
        }
        return droppedElement;
    }

    public Element dropFunctionFromExplorer(Element droppedElement, Object selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)) {
            ActionUsage function = (ActionUsage) droppedElement;
            if (this.objectSearchService.getObject(editingContext, diagramContext.diagram().getTargetObjectId())
                    .filter(ActionUsage.class::isInstance)
                    .filter(object -> this.commonQueryService.isFunction((ActionUsage) object))
                    .isPresent()) {
                // Handle diagrams on a function in a particular way (e.g. OAIB)
                if (this.findView(function, diagramContext).isEmpty()) {
                    this.revealParentView(function, this.commonQueryService.getSubFunctions(function), selectedNode, editingContext, diagramContext, convertedNodes);
                }
            } else if (this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isPresent()) {
                return droppedElement;
            } else if (selectedNode == null) {
                // We are dropping on the diagram, reveal the function in its parent function or allocating component if it exists.
                if (this.findView(function, diagramContext).isEmpty()) {
                    this.commonQueryService.getParentFunction(function)
                            .flatMap(parent -> this.findView(parent, diagramContext))
                            .or(() -> this.commonQueryService.getAllocatingComponent(function)
                                    .flatMap(component -> this.findView(component, diagramContext)))
                            .ifPresent(parentView -> {
                                if (this.moveView(function, parentView, editingContext, diagramContext, convertedNodes)) {
                                    var displayedDescendants = this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                                            .map(ActionUsage.class::cast)
                                            .filter(candidate -> this.findView(candidate, diagramContext).isPresent()).toList();
                                    this.commonQueryService.getAllocatingComponent(function)
                                            .ifPresent(component -> this.moveFunctionViews(displayedDescendants, component, parentView, editingContext, diagramContext, convertedNodes));
                                }
                            });
                }
            } else {
                // We are dropping on a component, and the function isn't allocated, we allocate it and display it.
                this.getComponentNode(selectedNode, editingContext, diagramContext)
                        .ifPresent(targetNode -> this.getComponent(targetNode, editingContext)
                                .filter(component -> this.commonQueryService.getArcadiaPerspective(function).equals(this.commonQueryService.getArcadiaPerspective(component)))
                                .filter(component -> this.commonQueryService.getAllocatingComponent(function).map(component::equals).orElse(true))
                                .ifPresent(targetComponent -> this.dropFunctionIntoComponent(function, null, targetComponent, targetNode, editingContext, diagramContext, convertedNodes)));
            }
        }
        return droppedElement;
    }

    public Element dropFunctionIntoFunctionFromDiagram(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        boolean distinctFunctions = droppedElement != targetElement
                && this.commonQueryService.isFunction(droppedElement)
                && this.commonQueryService.isFunction(targetElement);
        if (distinctFunctions
                && this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isEmpty()
                && this.commonQueryService.getArcadiaPerspective(droppedElement).equals(this.commonQueryService.getArcadiaPerspective(targetElement))) {
            this.commonQueryService.getAllocatingComponent((ActionUsage) targetElement)
                    .filter(this.commonQueryService::isComponent).ifPresent(targetComponent -> {
                        var previousOwner = droppedElement.getOwner();
                        if (previousOwner == targetElement || this.moveService.moveSemanticElement(droppedElement, targetElement).isSuccess()) {
                            if (!this.dropFunctionIntoComponent((ActionUsage) droppedElement, droppedNode, targetComponent, targetNode, editingContext, diagramContext, convertedNodes)
                                    && previousOwner != targetElement) {
                                this.moveService.moveSemanticElement(droppedElement, previousOwner);
                            }
                        }
                    });
        }
        return droppedElement;
    }

    /**
     * Reveals a parent and reparents its displayed children, restoring graphical requests if a child cannot be moved.
     */
    public void revealParentView(Element element, List<? extends Element> children, Object selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        Object parentView = this.commonQueryService.getParentFunction(element)
                .flatMap(parent -> this.findView(parent, diagramContext))
                .orElse(selectedNode);
        var previousCreations = List.copyOf(diagramContext.viewCreationRequests());
        var previousDeletions = List.copyOf(diagramContext.viewDeletionRequests());
        var elementView = this.diagramMutationElementService.createView(element, editingContext, diagramContext, parentView, convertedNodes);
        if (elementView != null) {
            for (var child : children) {
                if (this.findView(child, diagramContext).isPresent()
                        && !this.moveView(child, elementView, editingContext, diagramContext, convertedNodes)) {
                    diagramContext.viewCreationRequests().clear();
                    diagramContext.viewCreationRequests().addAll(previousCreations);
                    diagramContext.viewDeletionRequests().clear();
                    diagramContext.viewDeletionRequests().addAll(previousDeletions);
                    break;
                }
            }
        }
    }

    private boolean dropFunctionIntoComponent(ActionUsage function, Node droppedNode, PartUsage targetComponent, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (!this.moveFunctionHierarchy(function, this.commonQueryService.getComponents(function), targetComponent, targetNode, editingContext, diagramContext, convertedNodes)) {
            return false;
        }
        if (droppedNode != null && !this.getViewId(this.findView(function, diagramContext).orElseThrow()).equals(droppedNode.getId())
                && diagramContext.viewDeletionRequests().stream().noneMatch(request -> request.getElementId().equals(droppedNode.getId()))) {
            diagramContext.viewDeletionRequests().add(ViewDeletionRequest.newViewDeletionRequest().elementId(droppedNode.getId()).build());
        }
        return true;
    }

    /**
     * Reallocates the function and its descendants using the components supplied by the diagram.
     * Restores the previous allocations and view requests if a view cannot be moved.
     */
    public boolean moveFunctionHierarchy(ActionUsage function, List<PartUsage> candidates, PartUsage targetComponent, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var hierarchy = new ArrayList<>(List.of(function));
        hierarchy.addAll(this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                .map(ActionUsage.class::cast).toList());
        var components = new ArrayList<>(candidates);
        if (!components.contains(targetComponent)) {
            components.add(targetComponent);
        }
        var previousAllocations = new LinkedHashMap<ActionUsage, List<PartUsage>>();
        hierarchy.forEach(candidate -> previousAllocations.put(candidate, new ArrayList<>()));
        components.forEach(component -> this.commonQueryService.getPerformedActions(component, hierarchy::contains)
                .forEach(candidate -> previousAllocations.get(candidate).add(component)));
        var functionsToDisplay = hierarchy.stream()
                .filter(candidate -> candidate == function || this.findView(candidate, diagramContext).isPresent()).toList();
        var previousCreations = List.copyOf(diagramContext.viewCreationRequests());
        var previousDeletions = List.copyOf(diagramContext.viewDeletionRequests());
        var targetAllocation = List.of(targetComponent);
        previousAllocations.forEach((candidate, previous) -> this.setFunctionAllocations(candidate, previous, targetAllocation));
        if (!this.moveFunctionViews(functionsToDisplay, targetComponent, targetNode, editingContext, diagramContext, convertedNodes)) {
            previousAllocations.forEach((element, previous) -> this.setFunctionAllocations(element, targetAllocation, previous));
            diagramContext.viewCreationRequests().clear();
            diagramContext.viewCreationRequests().addAll(previousCreations);
            diagramContext.viewDeletionRequests().clear();
            diagramContext.viewDeletionRequests().addAll(previousDeletions);
            return false;
        }
        return true;
    }

    private void setFunctionAllocations(ActionUsage function, List<PartUsage> previousComponents, List<PartUsage> targetComponents) {
        if (!previousComponents.equals(targetComponents)) {
            previousComponents.stream().distinct().forEach(component -> this.commonDeletionService.deletePerformedActionUsage(component, function));
            targetComponents.forEach(component -> this.commonUpdateService.setPerformAction(component, function));
        }
    }

    private boolean moveFunctionViews(List<ActionUsage> functions, PartUsage component, Object targetView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        for (var function : functions) {
            var parent = this.getFunctionParent(function, component, diagramContext);
            var parentView = this.findView(parent, diagramContext).orElse(targetView);
            if (!this.moveView(function, parentView, editingContext, diagramContext, convertedNodes)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Moves an element view while preserving its displayed descendants and border nodes, and removes duplicate views.
     *
     * @param element
     *         the semantic element to display
     * @param parentView
     *         the target graphical parent
     * @param editingContext
     *         the current editing context
     * @param diagramContext
     *         the current diagram context
     * @param convertedNodes
     *         the converted node descriptions
     * @return whether the view could be created or reused
     */
    public boolean moveView(Element element, Object parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var finder = new NodeFinder(diagramContext.diagram());
        Object view = this.findView(element, diagramContext).orElse(null);
        String parentId = this.getViewId(parentView);
        String previousParentId = null;
        if (view instanceof Node node) {
            previousParentId = this.getViewId(finder.getParent(node));
        } else if (view instanceof ViewCreationRequest request) {
            previousParentId = request.getParentElementId();
        }
        if (!parentId.equals(previousParentId)) {
            Object previousView = view;
            view = this.diagramMutationElementService.createView(element, editingContext, diagramContext, parentView, convertedNodes);
            if (previousView instanceof Node previousNode && view != null) {
                this.recreateSubtreeViews(previousNode, this.getViewId(view), finder, diagramContext);
            }
        }
        if (view == null) {
            return false;
        }
        String retainedNodeId = this.getViewId(view);
        String elementId = this.identityService.getId(element);
        Object retainedView = view;
        diagramContext.viewCreationRequests().removeIf(request -> elementId.equals(request.getTargetObjectId()) && request != retainedView);
        finder.getAllNodesMatching(node -> elementId.equals(node.getTargetObjectId()) && !retainedNodeId.equals(node.getId())).forEach(node -> {
            if (diagramContext.viewDeletionRequests().stream().noneMatch(request -> request.getElementId().equals(node.getId()))) {
                diagramContext.viewDeletionRequests().add(ViewDeletionRequest.newViewDeletionRequest().elementId(node.getId()).build());
            }
        });
        return true;
    }

    private void recreateSubtreeViews(Node previousNode, String parentViewId, NodeFinder finder, DiagramContext diagramContext) {
        Set<String> existingNodeIds = new HashSet<>(finder.getAllNodesMatching(node -> true).stream().map(Node::getId).toList());
        diagramContext.viewCreationRequests().stream().map(this::getViewId).forEach(existingNodeIds::add);
        this.commonViewCreationRequestSubtreeService.addRecursiveViewCreationRequestsForSubtree(previousNode, parentViewId, diagramContext, existingNodeIds);
    }

    private Element getFunctionParent(ActionUsage function, PartUsage component, DiagramContext diagramContext) {
        var allocatedFunctions = this.commonQueryService.getAllocatedFunctions(component);
        var ancestor = this.commonQueryService.getParentFunction(function);
        while (ancestor.isPresent()) {
            var parent = ancestor.get();
            if (allocatedFunctions.contains(parent) && this.findView(parent, diagramContext).isPresent()) {
                return parent;
            }
            ancestor = this.commonQueryService.getParentFunction(parent);
        }
        return component;
    }

    public Optional<Object> findView(Element element, DiagramContext diagramContext) {
        String elementId = this.identityService.getId(element);
        return diagramContext.viewCreationRequests().stream()
                .filter(request -> elementId.equals(request.getTargetObjectId())).findFirst().map(Object.class::cast)
                .or(() -> new NodeFinder(diagramContext.diagram())
                        .getOneNodeMatching(node -> elementId.equals(node.getTargetObjectId())
                                && diagramContext.viewDeletionRequests().stream().noneMatch(request -> request.getElementId().equals(node.getId())))
                        .map(Object.class::cast));
    }

    private String getViewId(Object view) {
        String id;
        if (view instanceof ViewCreationRequest request) {
            id = new NodeIdProvider().getNodeId(request.getParentElementId(), request.getDescriptionId(), request.getContainmentKind(), request.getTargetObjectId());
        } else if (view instanceof Node node) {
            id = node.getId();
        } else {
            id = ((Diagram) view).getId();
        }
        return id;
    }

    private Optional<Node> getComponentNode(Object selectedNode, IEditingContext editingContext, DiagramContext diagramContext) {
        var finder = new NodeFinder(diagramContext.diagram());
        Object current = selectedNode;
        while (current instanceof Node node) {
            if (this.getComponent(node, editingContext).isPresent()) {
                return Optional.of(node);
            }
            current = finder.getParent(node);
        }
        return Optional.empty();
    }

    private Optional<PartUsage> getComponent(Node node, IEditingContext editingContext) {
        return this.objectSearchService.getObject(editingContext, node.getTargetObjectId())
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(this.commonQueryService::isComponent);
    }
}
