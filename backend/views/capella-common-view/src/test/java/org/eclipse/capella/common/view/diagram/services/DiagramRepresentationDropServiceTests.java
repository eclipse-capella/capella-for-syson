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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonMoveService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.DiagramStyle;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.components.NodeContainmentKind;
import org.eclipse.sirius.components.diagrams.components.NodeIdProvider;
import org.eclipse.sirius.components.diagrams.layoutdata.DiagramLayoutData;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.junit.jupiter.api.Test;

/**
 * Tests for OAB Operational Activity drop behavior.
 *
 * @author gdaniel
 */
public class DiagramRepresentationDropServiceTests extends AbstractSemanticTests {

    private static final String ACTIVITY_NODE_ID = "activity-node";

    private static final String DIAGRAM_TARGET_ID = "diagram-target";

    private static final String PARENT_NODE_ID = "parent-node";

    private static final String TARGET_NODE_ID = "target-node";

    private static final String VIEW_PREFIX = "view-";

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final OAMutationService oaMutationService = new OAMutationService();

    private final CommonDeletionService commonDeletionService = new CommonDeletionService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    @Test
    public void createFunctionViewWhenDroppedWithoutAllocationShouldAllocateAndCreateView() {
        var entity = this.createOperationalEntity();
        ActionUsage activity = this.oaMutationService.createOperationalActivityOA(entity);
        this.commonDeletionService.delete(this.commonQueryService.getFunctionAllocation(activity).orElseThrow());
        var diagramServices = new RecordingDiagramServices();
        var targetNode = this.createNode(entity.getElementId(), "entity-node");
        var diagramContext = this.createDiagramContext();

        this.createDropServices(Map.of(entity.getElementId(), entity), diagramServices)
                .dropFunctionFromExplorer(activity, targetNode, null, diagramContext, Map.of());

        assertEquals(Optional.of(entity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), diagramServices.createdElements);
    }

    @Test
    public void createFunctionViewWhenDroppedIntoAnotherOperationalEntityShouldReallocateAndMoveView() {
        var allocatingEntity = this.createOperationalEntity();
        var targetEntity = this.createOperationalEntity();
        ActionUsage activity = this.oaMutationService.createOperationalActivityOA(allocatingEntity);
        var diagramServices = new RecordingDiagramServices();
        var droppedNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID);
        var targetNode = this.createNode(targetEntity.getElementId(), "target-entity-node");
        var diagramContext = this.createDiagramContext();

        this.createDropServices(Map.of(), diagramServices)
                .dropFunctionIntoComponentFromDiagram(activity, droppedNode, targetEntity, targetNode, null, diagramContext, Map.of());

        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), diagramServices.createdElements);
        assertEquals(List.of(ACTIVITY_NODE_ID), diagramContext.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void createFunctionViewWhenDroppedIntoDiagramShouldPreserveAllocationAndCreateView() {
        var entity = this.createOperationalEntity();
        ActionUsage activity = this.oaMutationService.createOperationalActivityOA(entity);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext();
        var allocation = this.commonQueryService.getAllocatedFunctions(entity);

        this.createDropServices(Map.of(DIAGRAM_TARGET_ID, activity), diagramServices)
                .dropFunctionFromExplorer(activity, null, null, diagramContext, Map.of());

        assertEquals(allocation, this.commonQueryService.getAllocatedFunctions(entity));
        assertEquals(Optional.of(entity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), diagramServices.createdElements);
    }

    @Test
    public void createFunctionViewWhenDroppedFromExplorerInOAIBShouldUseDisplayedParent() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var parentNode = this.createNode(VIEW_PREFIX + parent.getElementId(), PARENT_NODE_ID);
        var diagramContext = this.createDiagramContext(parentNode);
        var diagramServices = new RecordingDiagramServices(VIEW_PREFIX);
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> VIEW_PREFIX + ((Element) invocation.getArgument(0)).getElementId());
        IObjectSearchService objectSearchService = (editingContext, objectId) -> Optional.<Object>of(parent).filter(element -> DIAGRAM_TARGET_ID.equals(objectId));

        new DiagramRepresentationDropService(new DiagramViewService(identity, diagramServices.elementService), mock(ISysMLMoveElementService.class), diagramServices.elementService,
                objectSearchService)
                .dropFunctionFromExplorer(child, null, null, diagramContext, Map.of());

        assertEquals(List.of(child), diagramServices.createdElements);
        assertEquals(PARENT_NODE_ID, diagramContext.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createFunctionViewWhenDroppedFromExplorerInOABShouldUseDisplayedParent() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var diagramContext = this.createDiagramContext(parentNode);
        var diagramServices = new RecordingDiagramServices();

        this.createDropServices(Map.of(DIAGRAM_TARGET_ID, parent), diagramServices)
                .dropFunctionFromExplorer(child, null, null, diagramContext, Map.of());

        assertEquals(List.of(child), diagramServices.createdElements);
        assertEquals(PARENT_NODE_ID, diagramContext.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createRequirementViewWhenDroppedFromExplorerInOAIBShouldOnlyCreateView() {
        Package structurePackage = this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement();
        RequirementUsage requirement = this.commonCreationService.createRequirement(structurePackage);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext();

        new OARepresentationDropServices(mock(IIdentityService.class), mock(ISysMLMoveElementService.class), diagramServices.elementService, new IObjectSearchService.NoOp(),
                mock(DiagramRepresentationDropService.class),
                new DiagramViewService(mock(IIdentityService.class), diagramServices.elementService))
                .dropIntoDiagramFromExplorer(requirement, null, null, diagramContext, Map.of());

        assertEquals(List.of(requirement), diagramServices.createdElements);
    }

    @Test
    public void createFunctionViewWhenDroppedOnActivityInAnotherComponentShouldPreserveAllocationAndViews() {
        var entity = this.createOperationalEntity();
        ActionUsage selectedActivity = this.oaMutationService.createOperationalActivityOA(entity);
        var sourceEntity = this.createOperationalEntity();
        ActionUsage droppedActivity = this.oaMutationService.createOperationalActivityOA(sourceEntity);
        var diagramServices = new RecordingDiagramServices();
        var activityNode = this.createNode(selectedActivity.getElementId(), ACTIVITY_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), "entity-node");
        when(entityNode.getChildNodes()).thenReturn(List.of(activityNode));
        var diagramContext = new DiagramContext(Diagram.newDiagram("diagram")
                .targetObjectId(DIAGRAM_TARGET_ID)
                .descriptionId("diagram-description")
                .nodes(List.of(entityNode))
                .edges(List.of())
                .style(DiagramStyle.newDiagramStyle().build())
                .layoutData(new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false))
                .build());

        this.createDropServices(Map.of(entity.getElementId(), entity, selectedActivity.getElementId(), selectedActivity), diagramServices)
                .dropFunctionFromExplorer(droppedActivity, activityNode, null, diagramContext, Map.of());

        assertEquals(Optional.of(sourceEntity), this.commonQueryService.getAllocatingComponent(droppedActivity));
        assertEquals(List.of(droppedActivity), this.commonQueryService.getAllocatedFunctions(sourceEntity));
        assertEquals(List.of(selectedActivity), this.commonQueryService.getAllocatedFunctions(entity));
        assertEquals(List.of(), diagramServices.createdElements);
        assertEquals(List.of(), diagramContext.viewCreationRequests());
        assertEquals(List.of(), diagramContext.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementActivityWhenDroppedOnActivityInAnotherComponentShouldUpdateParentAllocationAndView() {
        var sourceEntity = this.createOperationalEntity();
        var targetEntity = this.createOperationalEntity();
        var parentActivity = this.oaMutationService.createOperationalActivityOA(sourceEntity);
        var activity = this.oaMutationService.createOperationalActivityOA(parentActivity);
        var childActivity = this.oaMutationService.createOperationalActivityOA(activity);
        var targetActivity = this.oaMutationService.createOperationalActivityOA(targetEntity);
        var droppedNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID);
        var targetNode = this.createNode(targetActivity.getElementId(), TARGET_NODE_ID);
        var diagramContext = this.createDiagramContext();
        var diagramServices = new RecordingDiagramServices();

        this.createDropServices(Map.of(), diagramServices)
                .dropFunctionIntoFunctionFromDiagram(activity, droppedNode, targetActivity, targetNode, null, diagramContext, Map.of());

        assertEquals(targetActivity, activity.getOwner());
        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(childActivity));
        assertEquals(List.of(parentActivity), this.commonQueryService.getAllocatedFunctions(sourceEntity));
        verify(diagramServices.elementService).createView(same(activity), any(), same(diagramContext), same(targetNode), any());
        assertEquals(List.of(ACTIVITY_NODE_ID), diagramContext.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void moveSemanticElementActivityWhenDroppedOnOAIBActivityShouldPreserveAllocationAndCreateView() {
        var sourceEntity = this.createOperationalEntity();
        var targetEntity = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(sourceEntity);
        var targetActivity = this.oaMutationService.createOperationalActivityOA(targetEntity);
        var droppedNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID);
        var targetNode = this.createNode(targetActivity.getElementId(), TARGET_NODE_ID);
        var diagramContext = this.createDiagramContext(droppedNode, targetNode);
        var diagramServices = new RecordingDiagramServices();

        this.createOADropServices(diagramServices)
                .dropIntoOAIBActivity(activity, droppedNode, targetActivity, targetNode, null, diagramContext, Map.of());

        assertEquals(targetActivity, activity.getOwner());
        assertEquals(Optional.of(sourceEntity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), diagramServices.createdElements);
        assertEquals(TARGET_NODE_ID, diagramContext.viewCreationRequests().getFirst().getParentElementId());
        assertEquals(List.of(ACTIVITY_NODE_ID), diagramContext.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void moveSemanticElementActivityWhenDroppedOnOAIBActivityShouldPreserveDisplayedChildren() {
        var sourceEntity = this.createOperationalEntity();
        var targetEntity = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(sourceEntity);
        var child = this.oaMutationService.createOperationalActivityOA(activity);
        var grandchild = this.oaMutationService.createOperationalActivityOA(child);
        var targetActivity = this.oaMutationService.createOperationalActivityOA(targetEntity);
        var grandchildNode = this.createNode(grandchild.getElementId(), "grandchild-node", "grandchild-description", List.of());
        var childNode = this.createNode(child.getElementId(), "child-node", "child-description", List.of(grandchildNode));
        var activityNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID, "activity-description", List.of(childNode));
        var targetNode = this.createNode(targetActivity.getElementId(), TARGET_NODE_ID);
        var diagramContext = this.createDiagramContext(activityNode, targetNode);
        var diagramServices = new RecordingDiagramServices();

        this.createOADropServices(diagramServices)
                .dropIntoOAIBActivity(activity, activityNode, targetActivity, targetNode, null, diagramContext, Map.of());

        var activityView = diagramContext.viewCreationRequests().stream()
                .filter(request -> activity.getElementId().equals(request.getTargetObjectId()))
                .findFirst()
                .orElseThrow();
        var childView = diagramContext.viewCreationRequests().stream()
                .filter(request -> child.getElementId().equals(request.getTargetObjectId()))
                .findFirst()
                .orElseThrow();
        var grandchildView = diagramContext.viewCreationRequests().stream()
                .filter(request -> grandchild.getElementId().equals(request.getTargetObjectId()))
                .findFirst()
                .orElseThrow();

        assertEquals(3, diagramContext.viewCreationRequests().size());
        assertEquals(new NodeIdProvider().getNodeId(activityView.getParentElementId(), activityView.getDescriptionId(), activityView.getContainmentKind(), activityView.getTargetObjectId()),
                childView.getParentElementId());
        assertEquals(new NodeIdProvider().getNodeId(childView.getParentElementId(), childView.getDescriptionId(), childView.getContainmentKind(), childView.getTargetObjectId()),
                grandchildView.getParentElementId());
    }

    @Test
    public void moveSemanticElementRootFunctionWhenDroppedOnSDFBFunctionShouldPreserveOwner() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var originalOwner = rootFunction.getOwner();
        var targetFunction = this.commonCreationService.createFunction(rootFunction);
        var targetNode = this.createNode(targetFunction.getElementId(), TARGET_NODE_ID);

        this.createSADropServices().dropIntoSDFBFunction(rootFunction, this.createNode(rootFunction.getElementId(), "root-function-node"), targetFunction, targetNode,
                null, this.createDiagramContext(targetNode), Map.of());

        assertEquals(originalOwner, rootFunction.getOwner());
    }

    @Test
    public void moveSemanticElementFunctionWhenDroppedOnSDFBFunctionShouldUpdateParent() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var function = this.commonCreationService.createFunction(rootFunction);
        var targetFunction = this.commonCreationService.createFunction(rootFunction);
        var functionNode = this.createNode(function.getElementId(), "function-node");
        var targetNode = this.createNode(targetFunction.getElementId(), TARGET_NODE_ID);

        this.createSADropServices().dropIntoSDFBFunction(function, functionNode, targetFunction, targetNode,
                null, this.createDiagramContext(targetNode, functionNode), Map.of());

        assertEquals(targetFunction, function.getOwner());
    }

    @Test
    public void moveSemanticElementFunctionWhenDroppedOnSDFBBackgroundWithVisibleContextFunctionShouldMoveUnderContextView() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var contextFunction = this.commonCreationService.createFunction(rootFunction);
        var parent = this.commonCreationService.createFunction(contextFunction);
        var function = this.commonCreationService.createFunction(parent);
        var functionNode = this.createNode(function.getElementId(), "function-node");
        var contextNode = this.createNode(contextFunction.getElementId(), "context-node");
        var diagramContext = this.createDiagramContext(contextFunction.getElementId(), contextNode, functionNode);

        this.createSADropServices().dropIntoSDFBFunction(function, functionNode, contextFunction, null, null, diagramContext, Map.of());

        assertEquals(contextFunction, function.getOwner());
    }

    @Test
    public void moveSemanticElementFunctionWhenDroppedOnSDFBBackgroundWithoutVisibleContextFunctionShouldMoveToContextFunction() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var contextFunction = this.commonCreationService.createFunction(rootFunction);
        var parent = this.commonCreationService.createFunction(contextFunction);
        var function = this.commonCreationService.createFunction(parent);
        var functionNode = this.createNode(function.getElementId(), "function-node");
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID, "parent-description", List.of(functionNode));
        var diagramContext = this.createDiagramContext(contextFunction.getElementId(), parentNode);

        this.createSADropServices().dropIntoSDFBFunction(function, functionNode, contextFunction, null, null, diagramContext, Map.of());

        assertEquals(contextFunction, function.getOwner());
    }

    @Test
    public void moveSemanticElementActivityWhenDroppedOnItselfOrDescendantShouldPreserveModelAndViews() {
        var entity = this.createOperationalEntity();
        var parentActivity = this.oaMutationService.createOperationalActivityOA(entity);
        var childActivity = this.oaMutationService.createOperationalActivityOA(parentActivity);
        var originalOwner = parentActivity.getOwner();
        var diagramContext = this.createDiagramContext();
        var diagramServices = new RecordingDiagramServices();
        var dropServices = this.createDropServices(Map.of(), diagramServices);

        for (var target : List.of(parentActivity, childActivity)) {
            dropServices.dropFunctionIntoFunctionFromDiagram(parentActivity, this.createNode(parentActivity.getElementId(), PARENT_NODE_ID),
                    target, this.createNode(target.getElementId(), "target-node"), null, diagramContext, Map.of());
        }

        assertEquals(originalOwner, parentActivity.getOwner());
        assertEquals(parentActivity, childActivity.getOwner());
        assertEquals(Optional.of(entity), this.commonQueryService.getAllocatingComponent(parentActivity));
        assertEquals(List.of(), diagramServices.createdElements);
        assertEquals(List.of(), diagramContext.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementActivityFromDiagramWhenParentMovesShouldAllocateHiddenDescendantsWithoutChangingOwners() {
        var source = this.createOperationalEntity();
        var target = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(source);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var grandchild = this.oaMutationService.createOperationalActivityOA(child);
        var owner = parent.getOwner();
        var services = new RecordingDiagramServices();
        var context = this.createDiagramContext();
        var drops = this.createDropServices(Map.of(target.getElementId(), target), services);
        var targetNode = this.createNode(target.getElementId(), "target-node");

        drops.dropFunctionIntoComponentFromDiagram(parent, this.createNode(parent.getElementId(), PARENT_NODE_ID), target, targetNode, null, context, Map.of());
        drops.dropFunctionFromExplorer(parent, targetNode, null, context, Map.of());

        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(source));
        assertEquals(List.of(parent, child, grandchild), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(owner, parent.getOwner());
        assertEquals(parent, child.getOwner());
        assertEquals(child, grandchild.getOwner());
        assertEquals(List.of(parent), services.createdElements);
        assertEquals(1, context.viewCreationRequests().size());
    }

    @Test
    public void moveSemanticElementActivityFromExplorerWhenViewCannotBeCreatedShouldRestoreAllocationsAndRequests() {
        var source = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(source);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        this.commonDeletionService.delete(this.commonQueryService.getFunctionAllocation(child).orElseThrow());
        var services = new RecordingDiagramServices();
        when(services.elementService.createView(any(Element.class), any(), any(DiagramContext.class), any(), any())).thenReturn(null);
        var context = this.createDiagramContext();

        this.createDropServices(Map.of(source.getElementId(), source), services)
                .dropFunctionFromExplorer(parent, this.createNode(source.getElementId(), "source-node"), null, context, Map.of());

        assertEquals(List.of(parent), this.commonQueryService.getAllocatedFunctions(source));
        assertEquals(Optional.empty(), this.commonQueryService.getAllocatingComponent(child));
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementActivityFromExplorerWhenGraphicalIdsDifferShouldPlaceChildUnderDisplayedParent() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var parentNode = this.createNode(VIEW_PREFIX + parent.getElementId(), PARENT_NODE_ID);
        var entityNode = this.createNode("view-" + entity.getElementId(), "entity-node");
        when(entityNode.getChildNodes()).thenReturn(List.of(parentNode));
        var context = this.createDiagramContext(entityNode);
        var services = new RecordingDiagramServices("view-");
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> "view-" + ((Element) invocation.getArgument(0)).getElementId());
        IObjectSearchService objects = (editingContext, id) -> Optional.of(entity).filter(element -> id.equals(identity.getId(element))).map(Object.class::cast);

        new DiagramRepresentationDropService(new DiagramViewService(identity, services.elementService), mock(ISysMLMoveElementService.class), services.elementService, objects)
                .dropFunctionFromExplorer(child, entityNode, null, context, Map.of());

        assertEquals(List.of(child), services.createdElements);
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
        assertEquals(parent, child.getOwner());
        assertEquals(Optional.of(entity), this.commonQueryService.getAllocatingComponent(child));
    }

    @Test
    public void moveSemanticElementActivityFromDiagramWhenChildAlreadyInsideParentShouldReuseView() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var childNode = this.createNode(child.getElementId(), "child-node");
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), "entity-node");
        when(parentNode.getChildNodes()).thenReturn(List.of(childNode));
        when(entityNode.getChildNodes()).thenReturn(List.of(parentNode));
        var context = this.createDiagramContext(entityNode);
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionIntoFunctionFromDiagram(child, childNode, parent, parentNode, null, context, Map.of());

        assertEquals(parent, child.getOwner());
        assertEquals(List.of(), services.createdElements);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        assertEquals(List.of(parent, child), this.commonQueryService.getAllocatedFunctions(entity));
    }

    @Test
    public void moveSemanticElementActivityFromExplorerWhenIntermediateParentIsMissingShouldNestUnderNearestDisplayedAncestor() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var middle = this.oaMutationService.createOperationalActivityOA(parent);
        var child = this.oaMutationService.createOperationalActivityOA(middle);
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), "entity-node");
        when(entityNode.getChildNodes()).thenReturn(List.of(parentNode));
        var context = this.createDiagramContext(entityNode);
        var services = new RecordingDiagramServices();
        var drops = this.createDropServices(Map.of(entity.getElementId(), entity), services);

        drops.dropFunctionFromExplorer(child, entityNode, null, context, Map.of());
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
        drops.dropFunctionFromExplorer(middle, entityNode, null, context, Map.of());

        var middleView = context.viewCreationRequests().stream().filter(request -> request.getTargetObjectId().equals(middle.getElementId())).findFirst().orElseThrow();
        var childViews = context.viewCreationRequests().stream().filter(request -> request.getTargetObjectId().equals(child.getElementId())).toList();
        assertEquals(1, childViews.size());
        assertEquals(new NodeIdProvider().getNodeId(middleView.getParentElementId(), middleView.getDescriptionId(), middleView.getContainmentKind(), middleView.getTargetObjectId()),
                childViews.getFirst().getParentElementId());
        assertEquals(middle, child.getOwner());
    }

    @Test
    public void createFunctionViewWhenLogicalFunctionIsDroppedFromExplorerOnAnotherComponentShouldPreserveAllocationAndViews() {
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var source = this.commonCreationService.createComponent(structure);
        var target = this.commonCreationService.createComponent(structure);
        var function = this.commonCreationService.createFunction(source);
        var child = this.commonCreationService.createFunction(function);
        var owner = function.getOwner();
        var targetNode = this.createNode(target.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(target.getElementId(), target), services)
                .dropFunctionFromExplorer(function, targetNode, null, context, Map.of());

        assertEquals(List.of(function, child), this.commonQueryService.getAllocatedFunctions(source));
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(owner, function.getOwner());
        assertEquals(function, child.getOwner());
        assertEquals(List.of(), services.createdElements);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementWhenLogicalFunctionIsDroppedOnFunctionShouldMoveContainmentAndAllocation() {
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var source = this.commonCreationService.createComponent(structure);
        var target = this.commonCreationService.createComponent(structure);
        var function = this.commonCreationService.createFunction(source);
        var child = this.commonCreationService.createFunction(function);
        var parent = this.commonCreationService.createFunction(target);
        var functionNode = this.createNode(function.getElementId(), ACTIVITY_NODE_ID);
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var context = this.createDiagramContext(functionNode, parentNode);
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services)
                .dropFunctionIntoFunctionFromDiagram(function, functionNode, parent, parentNode, null, context, Map.of());

        assertEquals(parent, function.getOwner());
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(function));
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(child));
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
        assertEquals(List.of(ACTIVITY_NODE_ID), context.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void createFunctionViewWhenSystemFunctionIsDroppedFromExplorerOnAnotherComponentShouldPreserveAllocationAndViews() {
        var structure = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var source = this.commonCreationService.createComponent(structure);
        var target = this.commonCreationService.createComponent(structure);
        var function = this.commonCreationService.createFunction(source);
        var child = this.commonCreationService.createFunction(function);
        var owner = function.getOwner();
        var targetNode = this.createNode(target.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(target.getElementId(), target), services)
                .dropFunctionFromExplorer(function, targetNode, null, context, Map.of());

        assertEquals(List.of(function, child), this.commonQueryService.getAllocatedFunctions(source));
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(owner, function.getOwner());
        assertEquals(function, child.getOwner());
        assertEquals(List.of(), services.createdElements);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementWhenSystemFunctionIsDroppedOnFunctionShouldMoveContainmentAndAllocation() {
        var structure = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var source = this.commonCreationService.createComponent(structure);
        var target = this.commonCreationService.createComponent(structure);
        var function = this.commonCreationService.createFunction(source);
        var child = this.commonCreationService.createFunction(function);
        var parent = this.commonCreationService.createFunction(target);
        var functionNode = this.createNode(function.getElementId(), ACTIVITY_NODE_ID);
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var context = this.createDiagramContext(functionNode, parentNode);
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services)
                .dropFunctionIntoFunctionFromDiagram(function, functionNode, parent, parentNode, null, context, Map.of());

        assertEquals(parent, function.getOwner());
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(function));
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(child));
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
        assertEquals(List.of(ACTIVITY_NODE_ID), context.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void getAllocatedFunctionsWhenFunctionIsDroppedAcrossPerspectivesShouldPreserveAllocationAndViews() {
        var source = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(source);
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var target = this.commonCreationService.createComponent(structure);
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionIntoComponentFromDiagram(activity, this.createNode(activity.getElementId(), ACTIVITY_NODE_ID),
                target, this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(Optional.of(source), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(List.of(), services.createdElements);
    }

    @Test
    public void createFunctionViewWhenExplorerDropTargetsAnotherComponentShouldPreserveAllocationAndViews() {
        var source = this.createOperationalEntity();
        var target = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(source);
        var owner = activity.getOwner();
        var allocations = List.copyOf(source.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(target.getElementId(), target), services)
                .dropFunctionFromExplorer(activity, this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(owner, activity.getOwner());
        assertEquals(allocations, source.getOwnedRelationship());
        assertEquals(Optional.of(source), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(List.of(), services.createdElements);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void createFunctionViewWhenExplorerDropTargetsAllocatingComponentShouldPreserveAllocationAndCreateView() {
        var entity = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(entity);
        var allocations = List.copyOf(entity.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(entity.getElementId(), entity), services)
                .dropFunctionFromExplorer(activity, this.createNode(entity.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(allocations, entity.getOwnedRelationship());
        assertEquals(Optional.of(entity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), services.createdElements);
        assertEquals(TARGET_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createFunctionViewWhenExplorerDropsRootOperationalFunctionShouldPreserveModelAndViews() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var component = this.commonQueryService.getAllocatingComponent(root)
                .orElseGet(() -> this.commonCreationService.createComponent(perspective.getStructurePackage().getElement()));
        var owner = root.getOwner();
        var allocations = List.copyOf(component.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(component.getElementId(), component), services)
                .dropFunctionFromExplorer(root, this.createNode(component.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(owner, root.getOwner());
        assertEquals(allocations, component.getOwnedRelationship());
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenExplorerDropsRootLogicalFunctionShouldPreserveModelAndViews() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var component = this.commonQueryService.getAllocatingComponent(root)
                .orElseGet(() -> this.commonCreationService.createComponent(perspective.getStructurePackage().getElement()));
        var owner = root.getOwner();
        var allocations = List.copyOf(component.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(component.getElementId(), component), services)
                .dropFunctionFromExplorer(root, this.createNode(component.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(owner, root.getOwner());
        assertEquals(allocations, component.getOwnedRelationship());
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenExplorerDropsRootSystemFunctionShouldPreserveModelAndViews() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var component = this.commonQueryService.getAllocatingComponent(root)
                .orElseGet(() -> this.commonCreationService.createComponent(perspective.getStructurePackage().getElement()));
        var owner = root.getOwner();
        var allocations = List.copyOf(component.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(component.getElementId(), component), services)
                .dropFunctionFromExplorer(root, this.createNode(component.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(owner, root.getOwner());
        assertEquals(allocations, component.getOwnedRelationship());
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenDiagramDropsRootFunctionOnComponentShouldPreserveModelAndViews() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var owner = root.getOwner();
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionIntoComponentFromDiagram(root, this.createNode(root.getElementId(), ACTIVITY_NODE_ID),
                component, this.createNode(component.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(owner, root.getOwner());
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(component));
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void moveSemanticElementWhenDiagramDropsRootFunctionOnFunctionShouldNotAttemptMove() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var target = this.commonCreationService.createFunction(component);
        var services = new RecordingDiagramServices();
        var move = mock(ISysMLMoveElementService.class);
        var context = this.createDiagramContext();
        var drops = new DiagramRepresentationDropService(new DiagramViewService(mock(IIdentityService.class), services.elementService), move, services.elementService, new IObjectSearchService.NoOp());

        drops.dropFunctionIntoFunctionFromDiagram(root, this.createNode(root.getElementId(), ACTIVITY_NODE_ID), target,
                this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        verifyNoInteractions(move, services.elementService);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void moveSemanticElementWhenOAIBDropsRootActivityOnActivityShouldNotAttemptMove() {
        var root = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var target = this.oaMutationService.createOperationalActivityOA(this.createOperationalEntity());
        var services = new RecordingDiagramServices();
        var move = mock(ISysMLMoveElementService.class);
        var context = this.createDiagramContext();
        var drops = new DiagramRepresentationDropService(new DiagramViewService(mock(IIdentityService.class), services.elementService), move, services.elementService, new IObjectSearchService.NoOp());

        var oaDrops = new OARepresentationDropServices(mock(IIdentityService.class), move, services.elementService, new IObjectSearchService.NoOp(), drops,
                new DiagramViewService(mock(IIdentityService.class), services.elementService));

        oaDrops.dropIntoOAIBActivity(root, this.createNode(root.getElementId(), ACTIVITY_NODE_ID), target,
                this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        verifyNoInteractions(move, services.elementService);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    @Test
    public void createFunctionViewWhenBackgroundDropHasDisplayedParentShouldUseParentWithoutChangingModel() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var activity = this.oaMutationService.createOperationalActivityOA(parent);
        var parentNode = this.createNode(parent.getElementId(), PARENT_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), TARGET_NODE_ID);
        when(entityNode.getChildNodes()).thenReturn(List.of(parentNode));
        var context = this.createDiagramContext(entityNode);
        var allocations = List.copyOf(entity.getOwnedRelationship());
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(activity, null, null, context, Map.of());

        assertEquals(parent, activity.getOwner());
        assertEquals(allocations, entity.getOwnedRelationship());
        assertEquals(List.of(activity), services.createdElements);
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createFunctionViewWhenBackgroundDropHasHiddenParentShouldUseAllocatingComponent() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var parent = this.commonCreationService.createFunction(component);
        var function = this.commonCreationService.createFunction(parent);
        var componentNode = this.createNode(component.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext(componentNode);
        var allocations = List.copyOf(component.getOwnedRelationship());
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(function, null, null, context, Map.of());

        assertEquals(parent, function.getOwner());
        assertEquals(allocations, component.getOwnedRelationship());
        assertEquals(List.of(function), services.createdElements);
        assertEquals(TARGET_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createFunctionViewWhenBackgroundDropHasNoDisplayedContainerShouldNotCreateViews() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var function = this.commonCreationService.createFunction(component);
        var owner = function.getOwner();
        var allocations = List.copyOf(component.getOwnedRelationship());
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(function, null, null, context, Map.of());

        assertEquals(owner, function.getOwner());
        assertEquals(allocations, component.getOwnedRelationship());
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenBackgroundDropHasNoAllocationOrDisplayedParentShouldNotCreateViews() {
        var entity = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(entity);
        this.commonDeletionService.delete(this.commonQueryService.getFunctionAllocation(activity).orElseThrow());
        var entityNode = this.createNode(entity.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext(entityNode);
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(activity, null, null, context, Map.of());

        assertEquals(Optional.empty(), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(), context.viewCreationRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenBackgroundDropAlreadyHasAViewShouldReuseIt() {
        var entity = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(entity);
        var activityNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), TARGET_NODE_ID);
        when(entityNode.getChildNodes()).thenReturn(List.of(activityNode));
        var context = this.createDiagramContext(entityNode);
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(activity, null, null, context, Map.of());

        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        verifyNoInteractions(services.elementService);
    }

    @Test
    public void createFunctionViewWhenBackgroundDropIsRepeatedShouldReusePendingView() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var component = this.commonCreationService.createComponent(perspective.getStructurePackage().getElement());
        var function = this.commonCreationService.createFunction(component);
        var componentNode = this.createNode(component.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext(componentNode);
        var services = new RecordingDiagramServices();
        var drops = this.createDropServices(Map.of(), services);

        drops.dropFunctionFromExplorer(function, null, null, context, Map.of());
        drops.dropFunctionFromExplorer(function, null, null, context, Map.of());

        assertEquals(List.of(function), services.createdElements);
        assertEquals(1, context.viewCreationRequests().size());
        assertEquals(TARGET_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
    }

    @Test
    public void createFunctionViewWhenBackgroundParentIsRevealedShouldMoveDisplayedChildUnderParent() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var childNode = this.createNode(child.getElementId(), ACTIVITY_NODE_ID);
        var entityNode = this.createNode(entity.getElementId(), TARGET_NODE_ID);
        when(entityNode.getChildNodes()).thenReturn(List.of(childNode));
        var context = this.createDiagramContext(entityNode);
        var allocations = List.copyOf(entity.getOwnedRelationship());
        var services = new RecordingDiagramServices();

        this.createDropServices(Map.of(), services).dropFunctionFromExplorer(parent, null, null, context, Map.of());

        var parentView = context.viewCreationRequests().stream().filter(request -> parent.getElementId().equals(request.getTargetObjectId())).findFirst().orElseThrow();
        var childViews = context.viewCreationRequests().stream().filter(request -> child.getElementId().equals(request.getTargetObjectId())).toList();
        assertEquals(1, childViews.size());
        assertEquals(new NodeIdProvider().getNodeId(parentView.getParentElementId(), parentView.getDescriptionId(), parentView.getContainmentKind(), parentView.getTargetObjectId()),
                childViews.getFirst().getParentElementId());
        assertEquals(List.of(ACTIVITY_NODE_ID), context.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
        assertEquals(allocations, entity.getOwnedRelationship());
        assertEquals(parent, child.getOwner());
    }

    @Test
    public void createFunctionViewWhenBackgroundParentIsRevealedShouldReparentPendingChildWithoutDuplicateViews() {
        var entity = this.createOperationalEntity();
        var parent = this.oaMutationService.createOperationalActivityOA(entity);
        var child = this.oaMutationService.createOperationalActivityOA(parent);
        var entityNode = this.createNode(entity.getElementId(), TARGET_NODE_ID);
        var context = this.createDiagramContext(entityNode);
        var allocations = List.copyOf(entity.getOwnedRelationship());
        var services = new RecordingDiagramServices();
        var drops = this.createDropServices(Map.of(), services);

        drops.dropFunctionFromExplorer(child, null, null, context, Map.of());
        drops.dropFunctionFromExplorer(parent, null, null, context, Map.of());

        var parentView = context.viewCreationRequests().stream().filter(request -> parent.getElementId().equals(request.getTargetObjectId())).findFirst().orElseThrow();
        var childViews = context.viewCreationRequests().stream().filter(request -> child.getElementId().equals(request.getTargetObjectId())).toList();
        assertEquals(2, context.viewCreationRequests().size());
        assertEquals(1, childViews.size());
        assertEquals(new NodeIdProvider().getNodeId(parentView.getParentElementId(), parentView.getDescriptionId(), parentView.getContainmentKind(), parentView.getTargetObjectId()),
                childViews.getFirst().getParentElementId());
        assertEquals(List.of(), context.viewDeletionRequests());
        assertEquals(allocations, entity.getOwnedRelationship());
        assertEquals(parent, child.getOwner());
    }

    private OARepresentationDropServices createOADropServices(RecordingDiagramServices diagramServices) {
        IObjectSearchService objectSearchService = new IObjectSearchService.NoOp();
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        var sharedDropService = new DiagramRepresentationDropService(new DiagramViewService(identity, diagramServices.elementService), moveService,
                diagramServices.elementService, objectSearchService);
        return new OARepresentationDropServices(identity, moveService, diagramServices.elementService, objectSearchService, sharedDropService,
                new DiagramViewService(identity, diagramServices.elementService));
    }

    private SARepresentationDropServices createSADropServices() {
        var diagramServices = new RecordingDiagramServices();
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new SARepresentationDropServices(moveService, diagramServices.elementService, mock(DiagramMutationExposeService.class), new IObjectSearchService.NoOp(),
                this.createDropServices(Map.of(), diagramServices), new DiagramViewService(identity, diagramServices.elementService));
    }

    private DiagramRepresentationDropService createDropServices(Map<String, Object> objectsById, RecordingDiagramServices diagramServices) {
        IObjectSearchService objectSearchService = (editingContext, objectId) -> Optional.ofNullable(objectsById.get(objectId));
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new DiagramRepresentationDropService(new DiagramViewService(identity, diagramServices.elementService), moveService,
                diagramServices.elementService, objectSearchService);
    }

    private PartUsage createOperationalEntity() {
        Package structurePackage = this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement();
        return this.commonCreationService.createComponent(structurePackage);
    }

    private DiagramContext createDiagramContext(Node... nodes) {
        return this.createDiagramContext(DIAGRAM_TARGET_ID, nodes);
    }

    private DiagramContext createDiagramContext(String targetObjectId, Node... nodes) {
        var diagramLayoutData = new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false);
        return new DiagramContext(Diagram.newDiagram("diagram")
                .targetObjectId(targetObjectId)
                .descriptionId("diagram-description")
                .nodes(List.of(nodes))
                .edges(List.of())
                .style(DiagramStyle.newDiagramStyle().build())
                .layoutData(diagramLayoutData)
                .build());
    }

    private Node createNode(String targetObjectId, String nodeId) {
        Node node = mock(Node.class);
        when(node.getTargetObjectId()).thenReturn(targetObjectId);
        when(node.getId()).thenReturn(nodeId);
        return node;
    }

    private Node createNode(String targetObjectId, String nodeId, String descriptionId, List<Node> childNodes) {
        Node node = this.createNode(targetObjectId, nodeId);
        when(node.getDescriptionId()).thenReturn(descriptionId);
        when(node.getChildNodes()).thenReturn(childNodes);
        return node;
    }

    /**
     * Records requested diagram mutations.
     */
    private static final class RecordingDiagramServices {

        private final List<Element> createdElements = new ArrayList<>();

        private final DiagramMutationElementService elementService = mock(DiagramMutationElementService.class);

        private final String idPrefix;

        private RecordingDiagramServices() {
            this("");
        }

        private RecordingDiagramServices(String idPrefix) {
            this.idPrefix = idPrefix;
            when(this.elementService.getParentElementId(any(), any())).thenCallRealMethod();
            doAnswer(invocation -> this.recordView(invocation.getArgument(0), invocation.getArgument(2), invocation.getArgument(3)))
                    .when(this.elementService).createView(any(Element.class), any(), any(DiagramContext.class), any(), any());
        }

        private ViewCreationRequest recordView(Element element, DiagramContext diagramContext, Object parent) {
            this.createdElements.add(element);
            String parentId = diagramContext.diagram().getId();
            if (parent instanceof Node node) {
                parentId = node.getId();
            } else if (parent instanceof ViewCreationRequest request) {
                parentId = new NodeIdProvider().getNodeId(request.getParentElementId(), request.getDescriptionId(), request.getContainmentKind(), request.getTargetObjectId());
            }
            ViewCreationRequest request = ViewCreationRequest.newViewCreationRequest()
                    .parentElementId(parentId)
                    .descriptionId("description")
                    .targetObjectId(this.idPrefix + element.getElementId())
                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                    .build();
            diagramContext.viewCreationRequests().add(request);
            return request;
        }
    }
}
