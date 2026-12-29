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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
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
 * Handles graphical drops in PAB diagrams.
 *
 * @author gdaniel
 */
public class PABDiagramGraphicalDropService {

    private final IDiagramViewService diagramViewService;

    private final ISysMLMoveElementService moveService;

    private final PAMutationService paMutationService = new PAMutationService();

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final CommonDeletionService commonDeletionService = new CommonDeletionService();

    private final CommonUpdateService commonUpdateService = new CommonUpdateService();

    public PABDiagramGraphicalDropService(IDiagramViewService diagramViewService, ISysMLMoveElementService moveService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.moveService = Objects.requireNonNull(moveService);
    }

    public Element dropIntoDiagram(Element droppedElement, Node droppedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var structure = this.paQueryService.getPhysicalStructurePackage(droppedElement);
        if (structure.isPresent() && droppedElement instanceof PartUsage component && this.paQueryService.getDeployingHost(component).isEmpty()) {
            if (this.commonQueryService.isComponentActor(component)) {
                this.moveComponent(component, droppedNode, structure.get(), diagramContext.diagram(), editingContext, diagramContext, convertedNodes);
            } else if (this.commonQueryService.isNodeComponent(component) || this.commonQueryService.isBehaviorComponent(component)) {
                this.commonQueryService.getRootSystem(structure.get()).ifPresent(root -> {
                    var parent = this.diagramViewService.findView(root, diagramContext).orElse(diagramContext.diagram());
                    this.moveComponent(component, droppedNode, root, parent, editingContext, diagramContext, convertedNodes);
                });
            }
        }
        return droppedElement;
    }

    public Element dropIntoComponent(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var structure = this.paQueryService.getPhysicalStructurePackage(droppedElement);
        if (structure.isEmpty() || !structure.equals(this.paQueryService.getPhysicalStructurePackage(targetElement)) || droppedElement == targetElement) {
            return droppedElement;
        }
        if (droppedElement instanceof ActionUsage function && this.commonQueryService.isFunction(function)) {
            this.dropFunction(function, droppedNode, targetElement, targetNode, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof PartUsage component && targetElement instanceof PartUsage target) {
            var host = this.paQueryService.getDeployingHost(component);
            if (host.isPresent()) {
                if (this.diagramViewService.findView(host.get(), diagramContext).isPresent()
                        && this.paMutationService.setDeployingHost(component, target)
                        && !this.diagramViewService.moveView(component, droppedNode, targetNode, editingContext, diagramContext, convertedNodes)) {
                    this.paMutationService.setDeployingHost(component, host.get());
                }
            } else if (this.canReparentComponent(component, target)) {
                this.moveComponent(component, droppedNode, target, targetNode, editingContext, diagramContext, convertedNodes);
            }
        }
        return droppedElement;
    }

    private boolean canReparentComponent(PartUsage component, PartUsage target) {
        boolean canContainNode = this.commonQueryService.isNodeComponent(component) && this.paQueryService.canCreatePhysicalNodeComponent(target);
        boolean canContainBehavior = this.commonQueryService.isBehaviorComponent(component) && this.paQueryService.canCreatePhysicalBehaviorComponent(target);
        return (canContainNode || canContainBehavior) && !this.paQueryService.getComponentAncestorsPA(target).contains(component);
    }

    private void moveComponent(PartUsage component, Node sourceNode, Element owner, Object parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var previousOwner = component.getOwner();
        var isPreviousOwnerDifferent = previousOwner != owner;
        if (isPreviousOwnerDifferent && !this.moveService.moveSemanticElement(component, owner).isSuccess()) {
            return;
        }
        if (!this.diagramViewService.moveView(component, sourceNode, parentView, editingContext, diagramContext, convertedNodes) && isPreviousOwnerDifferent) {
            this.moveService.moveSemanticElement(component, previousOwner);
        }
    }

    private void dropFunction(ActionUsage function, Node sourceNode, Element target, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.getFunctionsPackage(function).flatMap(this.commonQueryService::getRootFunction).filter(function::equals).isPresent()) {
            return;
        }
        PartUsage allocator = null;
        if (target instanceof ActionUsage parent) {
            allocator = this.paQueryService.getPhysicalFunctionAllocatingComponent(parent).orElse(null);
        } else if (target instanceof PartUsage component && this.paQueryService.canAllocatePhysicalFunction(component)) {
            allocator = component;
        }
        var owner = function.getOwner();
        boolean changeOwner = target instanceof ActionUsage && owner != target;
        if (allocator != null && (!changeOwner || this.moveService.moveSemanticElement(function, target).isSuccess())) {
            boolean moved = this.allocateFunctionHierarchyAndMoveView(function, sourceNode, allocator, targetNode, editingContext, diagramContext, convertedNodes);
            if (!moved && changeOwner) {
                this.moveService.moveSemanticElement(function, owner);
            }
        }
    }

    private boolean allocateFunctionHierarchyAndMoveView(ActionUsage function, Node sourceNode, PartUsage targetComponent, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        // Keep cascading allocations in drop handlers until parent/leaf allocation rules are clarified, see #626 for more information.
        List<ActionUsage> hierarchy = new ArrayList<>(List.of(function));
        hierarchy.addAll(this.commonQueryService.getDescendants(function, this.commonQueryService::isFunction).stream()
                .map(ActionUsage.class::cast).toList());
        List<PartUsage> components = new ArrayList<>(this.commonQueryService.getComponents(function));
        components.addAll(this.commonQueryService.getNodeComponents(function));
        components.addAll(this.commonQueryService.getBehaviorComponents(function));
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
}
