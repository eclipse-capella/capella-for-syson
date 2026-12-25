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

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.components.NodeContainmentKind;
import org.eclipse.sirius.components.diagrams.components.NodeIdProvider;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.eclipse.syson.util.NodeFinder;
import org.springframework.stereotype.Service;

/**
 * Services related to SAB drop tools.
 *
 * @technical-debt This service should be removed as part of #552
 *
 * @author mbats
 */
@Service
public class SARepresentationDropServices {

    private final IDiagramViewService diagramViewService;

    private final DiagramRepresentationDropService diagramRepresentationDropService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final DiagramMutationExposeService diagramMutationExposeService;

    private final CommonQueryService commonQueryService;

    private final ISysMLMoveElementService moveService;

    public SARepresentationDropServices(ISysMLMoveElementService moveService, DiagramMutationElementService diagramMutationElementService,
            DiagramMutationExposeService diagramMutationExposeService, IObjectSearchService objectSearchService, DiagramRepresentationDropService diagramRepresentationDropService,
            IDiagramViewService diagramViewService) {
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.diagramRepresentationDropService = Objects.requireNonNull(diagramRepresentationDropService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.diagramMutationExposeService = Objects.requireNonNull(diagramMutationExposeService);
        this.commonQueryService = new CommonQueryService();
        this.moveService = moveService;
        Objects.requireNonNull(objectSearchService);
    }

    public Element dropIntoDiagramFromExplorer(Element droppedElement, Object selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)) {
            this.diagramRepresentationDropService.dropFunctionFromExplorer(droppedElement, selectedNode, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof PartUsage partUsage && this.isDroppableComponent(partUsage)) {
            this.revealNode(partUsage, selectedNode, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof FlowUsage flowUsage) {
            this.dropFunctionalExchange(flowUsage, editingContext, diagramContext, selectedNode, convertedNodes);
        } else if (droppedElement instanceof RequirementUsage) {
            this.diagramMutationElementService.createView(droppedElement, editingContext, diagramContext, selectedNode, convertedNodes);
        } else if (droppedElement instanceof ActionUsage actionUsage && this.commonQueryService.isFunctionalChain(actionUsage)) {
            this.diagramMutationElementService.createView(droppedElement, editingContext, diagramContext, selectedNode, convertedNodes);
        }
        return droppedElement;
    }

    public Element dropIntoComponentFromDiagram(Element droppedElement, Node droppedNode, Element targetElement, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)) {
            if (this.commonQueryService.isFunction(targetElement)) {
                this.diagramRepresentationDropService.dropFunctionIntoFunctionFromDiagram(droppedElement, droppedNode, targetElement, targetNode, editingContext, diagramContext, convertedNodes);
            } else {
                this.diagramRepresentationDropService.dropFunctionIntoComponentFromDiagram(droppedElement, droppedNode, targetElement, targetNode, editingContext, diagramContext, convertedNodes);
            }
        } else if (this.moveService != null && droppedElement instanceof PartUsage droppedComponent && targetElement instanceof PartUsage targetComponent
                && this.canReparentComponent(droppedComponent, targetComponent)) {
            this.moveService.moveSemanticElement(droppedElement, targetElement);
            this.diagramViewService.moveView(droppedElement, droppedNode, targetNode, editingContext, diagramContext, convertedNodes);
        }
        return droppedElement;
    }

    public ActionUsage dropIntoSDFBFunction(ActionUsage droppedFunction, Node droppedNode, ActionUsage targetFunction, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (droppedFunction != targetFunction
                && this.commonQueryService.getFunctionsPackage(droppedFunction).flatMap(this.commonQueryService::getRootFunction).filter(droppedFunction::equals).isEmpty()) {
            this.dropFunctionIntoSDFBFunction(droppedFunction, droppedNode, targetFunction, targetNode, editingContext, diagramContext, convertedNodes);
        }
        return droppedFunction;
    }

    private void dropFunctionIntoSDFBFunction(ActionUsage function, Node sourceNode, ActionUsage targetFunction, Node targetNode, IEditingContext editingContext,
            DiagramContext diagramContext, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var previousOwner = function.getOwner();
        if (previousOwner == targetFunction || this.moveService.moveSemanticElement(function, targetFunction).isSuccess()) {
            // Moving a function to the background should move it to the root function of the diagram if it is visible.
            Object targetView = Optional.<Object>ofNullable(targetNode)
                    .or(() -> this.findView(diagramContext, diagramContext.diagram().getTargetObjectId()))
                    .orElse(diagramContext.diagram());
            if (!this.diagramViewService.moveView(function, sourceNode, targetView, editingContext, diagramContext, convertedNodes) && previousOwner != targetFunction) {
                this.moveService.moveSemanticElement(function, previousOwner);
            }
        }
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

    private boolean isDroppableComponent(PartUsage partUsage) {
        return this.commonQueryService.isComponent(partUsage)
                && (this.commonQueryService.isComponentActor(partUsage));
    }

    private void dropFunctionalExchange(FlowUsage flowUsage, IEditingContext editingContext, DiagramContext diagramContext, Object selectedNode,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var sourcePort = this.commonQueryService.getFunctionalExchangeSource(flowUsage);
        var targetPort = this.commonQueryService.getFunctionalExchangeTarget(flowUsage);
        var sourceFunction = Optional.ofNullable(sourcePort)
                .map(Element::getOwner)
                .filter(this.commonQueryService::isFunction)
                .map(ActionUsage.class::cast);
        var targetFunction = Optional.ofNullable(targetPort)
                .map(Element::getOwner)
                .filter(this.commonQueryService::isFunction)
                .map(ActionUsage.class::cast);
        var sourceComponent = sourceFunction.flatMap(this.commonQueryService::getAllocatingComponent);
        var targetComponent = targetFunction.flatMap(this.commonQueryService::getAllocatingComponent);
        if (this.hasAllocatedEndpoints(sourceFunction, targetFunction, sourceComponent, targetComponent)
                && this.canRevealBorderNode(sourcePort, sourceFunction, editingContext, diagramContext, convertedNodes)
                && this.canRevealBorderNode(targetPort, targetFunction, editingContext, diagramContext, convertedNodes)) {
            var sourceFunctionContainer = this.revealNode(sourceComponent.get(), selectedNode, editingContext, diagramContext, convertedNodes);
            var targetFunctionContainer = this.revealNode(targetComponent.get(), selectedNode, editingContext, diagramContext, convertedNodes);
            var sourceFunctionView = sourceFunctionContainer.flatMap(parent -> this.revealNode(sourceFunction.get(), parent, editingContext, diagramContext, convertedNodes));
            var targetFunctionView = targetFunctionContainer.flatMap(parent -> this.revealNode(targetFunction.get(), parent, editingContext, diagramContext, convertedNodes));
            var sourcePortView = sourceFunctionView.flatMap(parent -> this.revealBorderNode(sourcePort, parent, editingContext, diagramContext, convertedNodes));
            var targetPortView = targetFunctionView.flatMap(parent -> this.revealBorderNode(targetPort, parent, editingContext, diagramContext, convertedNodes));
            int creationRequestCount = diagramContext.viewCreationRequests().size();
            if (sourcePortView.isPresent() && targetPortView.isPresent()) {
                Object exposedEdge = this.expose(flowUsage, editingContext, diagramContext, selectedNode, convertedNodes);
                if (exposedEdge == null) {
                    this.rollbackCreatedViews(diagramContext, creationRequestCount);
                }
            } else {
                this.rollbackCreatedViews(diagramContext, creationRequestCount);
            }
        }
    }

    private boolean hasAllocatedEndpoints(Optional<ActionUsage> sourceFunction, Optional<ActionUsage> targetFunction, Optional<PartUsage> sourceComponent,
            Optional<PartUsage> targetComponent) {
        return sourceFunction.isPresent() && targetFunction.isPresent()
                && sourceComponent.isPresent() && targetComponent.isPresent();
    }

    private void rollbackCreatedViews(DiagramContext diagramContext, int creationRequestCount) {
        while (diagramContext.viewCreationRequests().size() > creationRequestCount) {
            diagramContext.viewCreationRequests().remove(diagramContext.viewCreationRequests().size() - 1);
        }
    }

    private boolean canRevealBorderNode(Element element, Object parent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        return this.findView(diagramContext, element.getElementId()).isPresent()
                || this.diagramMutationElementService.getBorderNodeDescriptionIdForRendering(element, editingContext, diagramContext, parent, convertedNodes).isPresent();
    }

    private Optional<Object> revealNode(Element element, Object parent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var existingView = this.findView(diagramContext, element.getElementId());
        if (existingView.isPresent()) {
            return existingView;
        }
        return Optional.ofNullable(this.diagramMutationElementService.createView(element, editingContext, diagramContext, parent, convertedNodes));
    }

    private Optional<Object> revealBorderNode(Element element, Object parent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var existingView = this.findView(diagramContext, element.getElementId());
        if (existingView.isPresent()) {
            return existingView;
        }
        var descriptionId = this.diagramMutationElementService.getBorderNodeDescriptionIdForRendering(element, editingContext, diagramContext, parent, convertedNodes);
        return descriptionId.map(id -> this.diagramMutationElementService.createView(element, this.getParentElementId(parent, diagramContext), id, editingContext, diagramContext,
                NodeContainmentKind.BORDER_NODE));
    }

    private Optional<Object> findView(DiagramContext diagramContext, String targetObjectId) {
        return new NodeFinder(diagramContext.diagram()).getOneNodeMatching(node -> targetObjectId.equals(node.getTargetObjectId()))
                .<Object>map(node -> node)
                .or(() -> diagramContext.viewCreationRequests().stream()
                        .filter(viewCreationRequest -> targetObjectId.equals(viewCreationRequest.getTargetObjectId()))
                        .findFirst());
    }

    private String getParentElementId(Object parent, DiagramContext diagramContext) {
        String parentElementId = diagramContext.diagram().getId();
        if (parent instanceof Node node) {
            parentElementId = node.getId();
        } else if (parent instanceof ViewCreationRequest viewCreationRequest) {
            parentElementId = new NodeIdProvider().getNodeId(viewCreationRequest.getParentElementId(), viewCreationRequest.getDescriptionId(),
                    NodeContainmentKind.CHILD_NODE, viewCreationRequest.getTargetObjectId());
        }
        return parentElementId;
    }

    private Element expose(Element element, IEditingContext editingContext, DiagramContext diagramContext, Object selectedNode,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        Node targetNode = null;
        if (selectedNode instanceof Node node) {
            targetNode = node;
        }
        return this.diagramMutationExposeService.expose(element, editingContext, diagramContext, targetNode, convertedNodes);
    }
}
