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
package org.eclipse.capella.diagram.sab.view.services;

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
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.ViewDeletionRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;

/**
 * Handles graphical drops in SAB diagrams.
 *
 * @author gdaniel
 */
public class SABDiagramGraphicalDropService {

    private final IDiagramViewService diagramViewService;

    private final ISysMLMoveElementService moveService;

    private final CommonQueryService commonQueryService;

    private final CommonDeletionService commonDeletionService;

    private final CommonUpdateService commonUpdateService;

    public SABDiagramGraphicalDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.moveService = Objects.requireNonNull(moveService);
        this.commonQueryService = new CommonQueryService();
        this.commonDeletionService = new CommonDeletionService();
        this.commonUpdateService = new CommonUpdateService();
    }

    public Element dropIntoComponent(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)) {
            if (this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isEmpty()
                    && this.commonQueryService.isComponent(targetElement)
                    && this.commonQueryService.getArcadiaPerspective(droppedElement).equals(this.commonQueryService.getArcadiaPerspective(targetElement))) {
                this.allocateFunctionHierarchyAndMoveView((ActionUsage) droppedElement, droppedNode, (PartUsage) targetElement, targetNode, editingContext, diagramContext, convertedNodes);
            }
        } else if (droppedElement instanceof PartUsage droppedComponent && targetElement instanceof PartUsage targetComponent
                && this.canReparentComponent(droppedComponent, targetComponent)) {
            this.moveService.moveSemanticElement(droppedElement, targetElement);
            this.diagramViewService.moveView(droppedElement, droppedNode, targetNode, editingContext, diagramContext, convertedNodes);
        }
        return droppedElement;
    }

    public Element dropIntoFunction(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        boolean distinctFunctions = droppedElement != targetElement
                && this.commonQueryService.isFunction(droppedElement)
                && this.commonQueryService.isFunction(targetElement);
        if (distinctFunctions
                && this.commonQueryService.getFunctionsPackage(droppedElement).flatMap(this.commonQueryService::getRootFunction).filter(droppedElement::equals).isEmpty()
                && this.commonQueryService.getArcadiaPerspective(droppedElement).equals(this.commonQueryService.getArcadiaPerspective(targetElement))) {
            Optional<PartUsage> optionalTargetComponent = this.commonQueryService.getAllocatingComponent((ActionUsage) targetElement);
            if (optionalTargetComponent.isPresent()) {
                PartUsage targetComponent = optionalTargetComponent.get();
                Element previousOwner = droppedElement.getOwner();
                if (previousOwner == targetElement || this.moveService.moveSemanticElement(droppedElement, targetElement).isSuccess()) {
                    if (!this.allocateFunctionHierarchyAndMoveView((ActionUsage) droppedElement, droppedNode, targetComponent, targetNode,
                            editingContext, diagramContext, convertedNodes)
                            && previousOwner != targetElement) {
                        this.moveService.moveSemanticElement(droppedElement, previousOwner);
                    }
                }
            }
        }
        return droppedElement;
    }

    private boolean allocateFunctionHierarchyAndMoveView(ActionUsage function, Node sourceNode, PartUsage targetComponent, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        // Keep cascading allocations in drop handlers until parent/leaf allocation rules are clarified, see #626 for more information.
        List<ActionUsage> hierarchy = new ArrayList<>(List.of(function));
        hierarchy.addAll(this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                .map(ActionUsage.class::cast).toList());
        List<PartUsage> components = new ArrayList<>(this.commonQueryService.getComponents(function));
        if (this.commonQueryService.getArcadiaPerspective(function).filter(ArcadiaEngineeringPerspective.PhysicalArchitecture::equals).isPresent()) {
            components.addAll(this.commonQueryService.getNodeComponents(function));
            components.addAll(this.commonQueryService.getBehaviorComponents(function));
        }
        if (!components.contains(targetComponent)) {
            components.add(targetComponent);
        }
        Map<ActionUsage, List<PartUsage>> previousAllocations = new LinkedHashMap<>();
        hierarchy.forEach(candidate -> previousAllocations.put(candidate, new ArrayList<>()));
        components.forEach(component -> this.commonQueryService.getAllocatedFunctions(component).stream()
                .filter(hierarchy::contains)
                .forEach(candidate -> previousAllocations.get(candidate).add(component)));
        List<ViewCreationRequest> previousCreations = List.copyOf(diagramContext.viewCreationRequests());
        List<ViewDeletionRequest> previousDeletions = List.copyOf(diagramContext.viewDeletionRequests());
        List<PartUsage> targetAllocation = List.of(targetComponent);
        previousAllocations.forEach((candidate, previous) -> this.setFunctionAllocations(candidate, previous, targetAllocation));
        Element parent = this.getFunctionParent(function, targetComponent, diagramContext);
        Object parentView = this.diagramViewService.findView(parent, diagramContext).orElse(targetNode);
        boolean moved = this.diagramViewService.moveView(function, sourceNode, parentView, editingContext, diagramContext, convertedNodes);
        if (!moved) {
            previousAllocations.forEach((element, previous) -> this.setFunctionAllocations(element, targetAllocation, previous));
            diagramContext.viewCreationRequests().clear();
            diagramContext.viewCreationRequests().addAll(previousCreations);
            diagramContext.viewDeletionRequests().clear();
            diagramContext.viewDeletionRequests().addAll(previousDeletions);
        }
        return moved;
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

    private Element getFunctionParent(ActionUsage function, PartUsage component, DiagramContext diagramContext) {
        List<ActionUsage> allocatedFunctions = this.commonQueryService.getAllocatedFunctions(component);
        Optional<ActionUsage> ancestor = this.commonQueryService.getParentFunction(function);
        while (ancestor.isPresent()) {
            ActionUsage parent = ancestor.get();
            if (allocatedFunctions.contains(parent) && this.diagramViewService.findView(parent, diagramContext).isPresent()) {
                return parent;
            }
            ancestor = this.commonQueryService.getParentFunction(parent);
        }
        return component;
    }

    private boolean canReparentComponent(PartUsage droppedComponent, PartUsage targetComponent) {
        boolean isValidContainer = this.commonQueryService.isRootSystem(targetComponent)
                || this.commonQueryService.isComponentActor(targetComponent);
        return this.commonQueryService.isComponentActor(droppedComponent)
                && isValidContainer
                && !this.isSameOrDescendant(targetComponent, droppedComponent);
    }

    private boolean isSameOrDescendant(Element candidate, Element ancestor) {
        boolean result = candidate == ancestor;
        var current = candidate;
        while (!result && current.getOwner() != null) {
            Element owner = current.getOwner();
            result = owner == ancestor;
            current = owner;
        }
        return result;
    }
}
