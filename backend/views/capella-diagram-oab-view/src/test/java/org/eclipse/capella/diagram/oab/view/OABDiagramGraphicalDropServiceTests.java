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
package org.eclipse.capella.diagram.oab.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.DiagramRepresentationDropService;
import org.eclipse.capella.common.view.diagram.services.DiagramViewService;
import org.eclipse.capella.diagram.oab.view.services.OABDiagramGraphicalDropService;
import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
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
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.junit.jupiter.api.Test;

/**
 * Tests the OAB graphical drop services.
 *
 * @author gdaniel
 */
public class OABDiagramGraphicalDropServiceTests extends AbstractSemanticTests {

    private static final String ACTIVITY_NODE_ID = "activity-node";

    private static final String DIAGRAM_TARGET_ID = "diagram-target";

    private static final String PARENT_NODE_ID = "parent-node";

    private static final String TARGET_NODE_ID = "target-node";

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final OAMutationService oaMutationService = new OAMutationService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    @Test
    public void createFunctionViewWhenDroppedIntoAnotherOperationalEntityShouldReallocateAndMoveView() {
        var allocatingEntity = this.createOperationalEntity();
        var targetEntity = this.createOperationalEntity();
        ActionUsage activity = this.oaMutationService.createOperationalActivityOA(allocatingEntity);
        var diagramServices = new RecordingDiagramServices();
        var droppedNode = this.createNode(activity.getElementId(), ACTIVITY_NODE_ID);
        var targetNode = this.createNode(targetEntity.getElementId(), "target-entity-node");
        var diagramContext = this.createDiagramContext();

        this.createDropService(diagramServices)
                .dropIntoComponent(activity, droppedNode, targetEntity, targetNode, null, diagramContext, Map.of());

        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(activity), diagramServices.createdElements);
        assertEquals(List.of(ACTIVITY_NODE_ID), diagramContext.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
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

        this.createDropService(diagramServices)
                .dropIntoActivity(activity, droppedNode, targetActivity, targetNode, null, diagramContext, Map.of());

        assertEquals(targetActivity, activity.getOwner());
        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(Optional.of(targetEntity), this.commonQueryService.getAllocatingComponent(childActivity));
        assertEquals(List.of(parentActivity), this.commonQueryService.getAllocatedFunctions(sourceEntity));
        verify(diagramServices.elementService).createView(same(activity), any(), same(diagramContext), same(targetNode), any());
        assertEquals(List.of(ACTIVITY_NODE_ID), diagramContext.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
    }

    @Test
    public void moveSemanticElementActivityWhenDroppedOnItselfOrDescendantShouldPreserveModelAndViews() {
        var entity = this.createOperationalEntity();
        var parentActivity = this.oaMutationService.createOperationalActivityOA(entity);
        var childActivity = this.oaMutationService.createOperationalActivityOA(parentActivity);
        var originalOwner = parentActivity.getOwner();
        var diagramContext = this.createDiagramContext();
        var diagramServices = new RecordingDiagramServices();
        var dropServices = this.createDropService(diagramServices);

        for (var target : List.of(parentActivity, childActivity)) {
            dropServices.dropIntoActivity(parentActivity, this.createNode(parentActivity.getElementId(), PARENT_NODE_ID),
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
        var drops = this.createDropService(services);
        var targetNode = this.createNode(target.getElementId(), "target-node");

        drops.dropIntoComponent(parent, this.createNode(parent.getElementId(), PARENT_NODE_ID), target, targetNode, null, context, Map.of());
        this.createExplorerDropService(Map.of(target.getElementId(), target), services).dropFunctionFromExplorer(parent, targetNode, null, context, Map.of());

        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(source));
        assertEquals(List.of(parent, child, grandchild), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(owner, parent.getOwner());
        assertEquals(parent, child.getOwner());
        assertEquals(child, grandchild.getOwner());
        assertEquals(List.of(parent), services.createdElements);
        assertEquals(1, context.viewCreationRequests().size());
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

        this.createDropService(services).dropIntoActivity(child, childNode, parent, parentNode, null, context, Map.of());

        assertEquals(parent, child.getOwner());
        assertEquals(List.of(), services.createdElements);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
        assertEquals(List.of(parent, child), this.commonQueryService.getAllocatedFunctions(entity));
    }

    @Test
    public void getAllocatedFunctionsWhenFunctionIsDroppedAcrossPerspectivesShouldPreserveAllocationAndViews() {
        var source = this.createOperationalEntity();
        var activity = this.oaMutationService.createOperationalActivityOA(source);
        var structure = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        var target = this.commonCreationService.createComponent(structure);
        var context = this.createDiagramContext();
        var services = new RecordingDiagramServices();

        this.createDropService(services).dropIntoComponent(activity, this.createNode(activity.getElementId(), ACTIVITY_NODE_ID),
                target, this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        assertEquals(Optional.of(source), this.commonQueryService.getAllocatingComponent(activity));
        assertEquals(List.of(), this.commonQueryService.getAllocatedFunctions(target));
        assertEquals(List.of(), services.createdElements);
    }

    private OABDiagramGraphicalDropService createDropService(RecordingDiagramServices diagramServices) {
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new OABDiagramGraphicalDropService(new DiagramViewService(identity, diagramServices.elementService), moveService);
    }

    private DiagramRepresentationDropService createExplorerDropService(Map<String, Object> objectsById, RecordingDiagramServices diagramServices) {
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
        var diagramLayoutData = new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false);
        return new DiagramContext(Diagram.newDiagram("diagram")
                .targetObjectId(DIAGRAM_TARGET_ID)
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

    /**
     * Records requested diagram mutations.
     */
    private static final class RecordingDiagramServices {

        private final List<Element> createdElements = new ArrayList<>();

        private final DiagramMutationElementService elementService = mock(DiagramMutationElementService.class);

        private RecordingDiagramServices() {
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
                    .targetObjectId(element.getElementId())
                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                    .build();
            diagramContext.viewCreationRequests().add(request);
            return request;
        }
    }
}
