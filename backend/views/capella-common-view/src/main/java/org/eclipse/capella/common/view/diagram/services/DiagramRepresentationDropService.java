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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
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

    private final IObjectSearchService objectSearchService;

    private final CommonDeletionService commonDeletionService;

    private final CommonUpdateService commonUpdateService;

    private final IDiagramViewService diagramViewService;

    public DiagramRepresentationDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService, DiagramMutationElementService diagramMutationElementService,
            IObjectSearchService objectSearchService) {
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.commonDeletionService = new CommonDeletionService();
        this.commonUpdateService = new CommonUpdateService();
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
    }

    public Element dropFunctionIntoComponentFromDiagram(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)
                && this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isEmpty()
                && this.commonQueryService.isComponent(targetElement)
                && this.commonQueryService.getArcadiaPerspective(droppedElement).equals(this.commonQueryService.getArcadiaPerspective(targetElement))) {
            this.moveFunctionHierarchy((ActionUsage) droppedElement, droppedNode, (PartUsage) targetElement, targetNode,
                    editingContext, diagramContext, convertedNodes);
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
                if (this.diagramViewService.findView(function, diagramContext).isEmpty()) {
                    this.revealParentView(function, this.commonQueryService.getSubFunctions(function), selectedNode, editingContext, diagramContext, convertedNodes);
                }
            } else if (this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isPresent()) {
                return droppedElement;
            } else if (selectedNode == null) {
                // We are dropping on the diagram, reveal the function in its parent function or allocating component if it exists.
                if (this.diagramViewService.findView(function, diagramContext).isEmpty()) {
                    this.commonQueryService.getParentFunction(function)
                            .flatMap(parent -> this.diagramViewService.findView(parent, diagramContext))
                            .or(() -> this.commonQueryService.getAllocatingComponent(function)
                                    .flatMap(component -> this.diagramViewService.findView(component, diagramContext)))
                            .ifPresent(parentView -> {
                                if (this.revealOrMoveViewFromExplorer(function, parentView, editingContext, diagramContext, convertedNodes)) {
                                    var displayedDescendants = this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                                            .map(ActionUsage.class::cast)
                                            .filter(candidate -> this.diagramViewService.findView(candidate, diagramContext).isPresent()).toList();
                                    this.commonQueryService.getAllocatingComponent(function)
                                            .ifPresent(component -> this.moveFunctionViewsFromExplorer(displayedDescendants, component, parentView, editingContext, diagramContext, convertedNodes));
                                }
                            });
                }
            } else {
                // We are dropping on a component, and the function isn't allocated, we allocate it and display it.
                this.getComponentNode(selectedNode, editingContext, diagramContext)
                        .ifPresent(targetNode -> this.getComponent(targetNode, editingContext)
                                .filter(component -> this.commonQueryService.getArcadiaPerspective(function).equals(this.commonQueryService.getArcadiaPerspective(component)))
                                .filter(component -> this.commonQueryService.getAllocatingComponent(function).map(component::equals).orElse(true))
                                .ifPresent(targetComponent -> this.moveFunctionHierarchy(function, null, targetComponent, targetNode,
                                        editingContext, diagramContext, convertedNodes)));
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
                            if (!this.moveFunctionHierarchy((ActionUsage) droppedElement, droppedNode, targetComponent, targetNode,
                                    editingContext, diagramContext, convertedNodes)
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
                .flatMap(parent -> this.diagramViewService.findView(parent, diagramContext))
                .orElse(selectedNode);
        var previousCreations = List.copyOf(diagramContext.viewCreationRequests());
        var previousDeletions = List.copyOf(diagramContext.viewDeletionRequests());
        var elementView = this.diagramMutationElementService.createView(element, editingContext, diagramContext, parentView, convertedNodes);
        if (elementView != null) {
            for (var child : children) {
                if (this.diagramViewService.findView(child, diagramContext).isPresent()
                        && !this.revealOrMoveViewFromExplorer(child, elementView, editingContext, diagramContext, convertedNodes)) {
                    diagramContext.viewCreationRequests().clear();
                    diagramContext.viewCreationRequests().addAll(previousCreations);
                    diagramContext.viewDeletionRequests().clear();
                    diagramContext.viewDeletionRequests().addAll(previousDeletions);
                    break;
                }
            }
        }
    }

    /**
     * Reallocates the function hierarchy and moves its displayed subtree.
     * <p>
     * Restores previous allocations and view requests on graphical failure.
     * </p>
     */
    public boolean moveFunctionHierarchy(ActionUsage function, Node sourceNode, PartUsage targetComponent, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        // Keep cascading allocations in drop handlers until parent/leaf allocation rules are clarified, see #626 for more information.
        var hierarchy = new ArrayList<>(List.of(function));
        hierarchy.addAll(this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                .map(ActionUsage.class::cast).toList());
        var components = new ArrayList<>(this.commonQueryService.getComponents(function));
        if (this.commonQueryService.getArcadiaPerspective(function).filter(ArcadiaEngineeringPerspective.PhysicalArchitecture::equals).isPresent()) {
            components.addAll(this.commonQueryService.getNodeComponents(function));
            components.addAll(this.commonQueryService.getBehaviorComponents(function));
        }
        if (!components.contains(targetComponent)) {
            components.add(targetComponent);
        }
        var previousAllocations = new LinkedHashMap<ActionUsage, List<PartUsage>>();
        hierarchy.forEach(candidate -> previousAllocations.put(candidate, new ArrayList<>()));
        components.forEach(component -> this.commonQueryService.getAllocatedFunctions(component).stream()
                .filter(hierarchy::contains)
                .forEach(candidate -> previousAllocations.get(candidate).add(component)));
        var previousCreations = List.copyOf(diagramContext.viewCreationRequests());
        var previousDeletions = List.copyOf(diagramContext.viewDeletionRequests());
        var targetAllocation = List.of(targetComponent);
        previousAllocations.forEach((candidate, previous) -> this.setFunctionAllocations(candidate, previous, targetAllocation));
        boolean moved;
        if (sourceNode == null) {
            // #552: Explorer callers retain their existing reveal and reorganization behavior until their own refactoring.
            var functionsToDisplay = hierarchy.stream()
                    .filter(candidate -> candidate == function || this.diagramViewService.findView(candidate, diagramContext).isPresent()).toList();
            moved = this.moveFunctionViewsFromExplorer(functionsToDisplay, targetComponent, targetNode, editingContext, diagramContext, convertedNodes);
        } else {
            var parent = this.getFunctionParent(function, targetComponent, diagramContext);
            var parentView = this.diagramViewService.findView(parent, diagramContext).orElse(targetNode);
            moved = this.diagramViewService.moveView(function, sourceNode, parentView, editingContext, diagramContext, convertedNodes);
        }
        if (!moved) {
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
            previousComponents.stream().distinct()
                    .flatMap(component -> this.commonQueryService.getFunctionAllocations(component).stream())
                    .filter(allocation -> function.equals(allocation.referencedFeatureTarget()))
                    .forEach(this.commonDeletionService::delete);
            targetComponents.forEach(component -> this.commonUpdateService.setAllocatingComponent(function, component));
        }
    }

    private boolean moveFunctionViewsFromExplorer(List<ActionUsage> functions, PartUsage component, Object targetView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        for (var function : functions) {
            var parent = this.getFunctionParent(function, component, diagramContext);
            var parentView = this.diagramViewService.findView(parent, diagramContext).orElse(targetView);
            if (!this.revealOrMoveViewFromExplorer(function, parentView, editingContext, diagramContext, convertedNodes)) {
                return false;
            }
        }
        return true;
    }

    private boolean revealOrMoveViewFromExplorer(Element element, Object parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        // #552: Keep Explorer creation and pending-request replacement outside the existing-node move API.
        Object view = this.diagramViewService.findView(element, diagramContext).orElse(null);
        boolean result;
        if (view instanceof Node node) {
            result = this.diagramViewService.moveView(element, node, parentView, editingContext, diagramContext, convertedNodes);
        } else if (view instanceof ViewCreationRequest request && request.getParentElementId().equals(this.diagramViewService.getViewId(parentView, diagramContext))) {
            result = true;
        } else {
            var creation = this.diagramMutationElementService.createView(element, editingContext, diagramContext, parentView, convertedNodes);
            result = creation != null;
            if (result) {
                diagramContext.viewCreationRequests().remove(view);
            }
        }
        return result;
    }

    private Element getFunctionParent(ActionUsage function, PartUsage component, DiagramContext diagramContext) {
        var allocatedFunctions = this.commonQueryService.getAllocatedFunctions(component);
        var ancestor = this.commonQueryService.getParentFunction(function);
        while (ancestor.isPresent()) {
            var parent = ancestor.get();
            if (allocatedFunctions.contains(parent) && this.diagramViewService.findView(parent, diagramContext).isPresent()) {
                return parent;
            }
            ancestor = this.commonQueryService.getParentFunction(parent);
        }
        return component;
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
