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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.capella.common.view.diagram.services.DiagramRepresentationDropService;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.eclipse.syson.util.NodeFinder;

/**
 * Handles explorer and diagram drops in PAB diagrams.
 *
 * @author tbezierslafosse
 */
public class PABRepresentationDropService {

    private final IObjectSearchService objectSearchService;

    private final ISysMLMoveElementService moveService;

    private final PAMutationService paMutationService = new PAMutationService();

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final DiagramRepresentationDropService diagramRepresentationDropService;

    public PABRepresentationDropService(IObjectSearchService objectSearchService, DiagramRepresentationDropService diagramRepresentationDropService, ISysMLMoveElementService moveService) {
        this.moveService = Objects.requireNonNull(moveService);
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.diagramRepresentationDropService = Objects.requireNonNull(diagramRepresentationDropService);
    }

    public Element dropIntoDiagram(Element droppedElement, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var structure = this.paQueryService.getPhysicalStructurePackage(droppedElement);
        if (structure.isPresent() && droppedElement instanceof PartUsage component && this.paQueryService.getDeployingHost(component).isEmpty()) {
            if (this.commonQueryService.isComponentActor(component)) {
                this.moveComponent(component, structure.get(), diagramContext.diagram(), editingContext, diagramContext, convertedNodes);
            } else if (this.commonQueryService.isNodeComponent(component) || this.commonQueryService.isBehaviorComponent(component)) {
                this.commonQueryService.getRootSystem(structure.get()).ifPresent(root -> {
                    var parent = this.diagramRepresentationDropService.findView(root, diagramContext).orElse(diagramContext.diagram());
                    this.moveComponent(component, root, parent, editingContext, diagramContext, convertedNodes);
                });
            }
        }
        return droppedElement;
    }

    public Element dropIntoComponentFromDiagram(Element droppedElement, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var structure = this.paQueryService.getPhysicalStructurePackage(droppedElement);
        if (structure.isEmpty() || !structure.equals(this.paQueryService.getPhysicalStructurePackage(targetElement)) || droppedElement == targetElement) {
            return droppedElement;
        }
        if (droppedElement instanceof ActionUsage function && this.commonQueryService.isFunction(function)) {
            this.dropFunction(function, targetElement, targetNode, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof PartUsage component && targetElement instanceof PartUsage target) {
            var host = this.paQueryService.getDeployingHost(component);
            if (host.isPresent()) {
                this.moveDeployment(component, host.get(), target, targetNode, editingContext, diagramContext, convertedNodes);
            } else if (this.canReparentComponent(component, target)) {
                this.moveComponent(component, target, targetNode, editingContext, diagramContext, convertedNodes);
            }
        }
        return droppedElement;
    }

    private boolean canReparentComponent(PartUsage component, PartUsage target) {
        boolean canContainNode = this.commonQueryService.isNodeComponent(component) && this.paQueryService.canCreatePhysicalNodeComponent(target);
        boolean canContainBehavior = this.commonQueryService.isBehaviorComponent(component) && this.paQueryService.canCreatePhysicalBehaviorComponent(target);
        return (canContainNode || canContainBehavior) && !this.paQueryService.getComponentAncestorsPA(target).contains(component);
    }

    private void moveDeployment(PartUsage component, PartUsage host, PartUsage target, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.diagramRepresentationDropService.findView(host, diagramContext).isEmpty()) {
            return;
        }
        if (this.paMutationService.setDeployingHost(component, target)
                && !this.diagramRepresentationDropService.moveView(component, targetNode, editingContext, diagramContext, convertedNodes)) {
            this.paMutationService.setDeployingHost(component, host);
        }
    }

    private void moveComponent(PartUsage component, Element owner, Object parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var previousOwner = component.getOwner();
        var isPreviousOwnerDifferent = previousOwner != owner;
        if (isPreviousOwnerDifferent && !this.moveService.moveSemanticElement(component, owner).isSuccess()) {
            return;
        }
        if (!this.diagramRepresentationDropService.moveView(component, parentView, editingContext, diagramContext, convertedNodes) && isPreviousOwnerDifferent) {
            this.moveService.moveSemanticElement(component, previousOwner);
        }
    }

    private void dropFunction(ActionUsage function, Element target, Node targetNode, IEditingContext editingContext, DiagramContext diagramContext,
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
            var components = new ArrayList<>(this.commonQueryService.getComponents(function));
            components.addAll(this.commonQueryService.getNodeComponents(function));
            components.addAll(this.commonQueryService.getBehaviorComponents(function));
            boolean moved = this.diagramRepresentationDropService.moveFunctionHierarchy(function, components, allocator, targetNode, editingContext, diagramContext, convertedNodes);
            if (!moved && changeOwner) {
                this.moveService.moveSemanticElement(function, owner);
            }
        }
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
                && this.diagramRepresentationDropService.findView(function, diagramContext).isEmpty()) {
            this.commonQueryService.getParentFunction(function)
                    .flatMap(parent -> this.diagramRepresentationDropService.findView(parent, diagramContext))
                    .or(() -> this.paQueryService.getPhysicalFunctionAllocatingComponent(function)
                            .flatMap(component -> this.diagramRepresentationDropService.findView(component, diagramContext)))
                    .ifPresent(parentView -> this.diagramRepresentationDropService.moveView(function, parentView, editingContext, diagramContext, convertedNodes));
        } else if (droppedElement instanceof PartUsage component && this.paQueryService.isPhysicalComponent(component)) {
            this.revealComponent(component, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof RequirementUsage requirement && this.diagramRepresentationDropService.findView(requirement, diagramContext).isEmpty()) {
            this.objectSearchService.getObject(editingContext, diagramContext.diagram().getTargetObjectId())
                    .filter(Element.class::isInstance)
                    .map(Element.class::cast)
                    .filter(target -> this.commonQueryService.getRequirements(target).contains(requirement))
                    .ifPresent(target -> this.diagramRepresentationDropService.moveView(requirement, diagramContext.diagram(), editingContext, diagramContext, convertedNodes));
        }
        return droppedElement;
    }

    private void revealComponent(PartUsage component, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.diagramRepresentationDropService.findView(component, diagramContext).isPresent()) {
            return;
        }

        var parentView = this.getPossibleParents(component).stream()
                .flatMap(parent -> this.diagramRepresentationDropService.findView(parent, diagramContext).stream())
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
                .takeWhile(ancestor -> this.diagramRepresentationDropService.findView(ancestor, diagramContext).isEmpty())
                .anyMatch(newParent::equals);
    }
}
