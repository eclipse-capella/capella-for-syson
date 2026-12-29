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
package org.eclipse.capella.diagram.oaib.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.DiagramViewService;
import org.eclipse.capella.diagram.oaib.view.services.OAIBDiagramGraphicalDropService;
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
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.junit.jupiter.api.Test;

/**
 * Tests the OAIB graphical drop services.
 *
 * @author gdaniel
 */
public class OAIBDiagramGraphicalDropServiceTests extends AbstractSemanticTests {

    private static final String ACTIVITY_NODE_ID = "activity-node";

    private static final String DIAGRAM_TARGET_ID = "diagram-target";

    private static final String TARGET_NODE_ID = "target-node";

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final OAMutationService oaMutationService = new OAMutationService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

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

        this.createDropService(diagramServices)
                .dropIntoActivity(activity, droppedNode, targetActivity, targetNode, null, diagramContext, Map.of());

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

        this.createDropService(diagramServices)
                .dropIntoActivity(activity, activityNode, targetActivity, targetNode, null, diagramContext, Map.of());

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
    public void moveSemanticElementWhenOAIBDropsRootActivityOnActivityShouldNotAttemptMove() {
        var root = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var target = this.oaMutationService.createOperationalActivityOA(this.createOperationalEntity());
        var services = new RecordingDiagramServices();
        var move = mock(ISysMLMoveElementService.class);
        var context = this.createDiagramContext();
        var drops = new OAIBDiagramGraphicalDropService(new DiagramViewService(mock(IIdentityService.class), services.elementService, mock(IObjectSearchService.class)), move);

        drops.dropIntoActivity(root, this.createNode(root.getElementId(), ACTIVITY_NODE_ID), target,
                this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        verifyNoInteractions(move, services.elementService);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    private OAIBDiagramGraphicalDropService createDropService(RecordingDiagramServices diagramServices) {
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new OAIBDiagramGraphicalDropService(new DiagramViewService(identity, diagramServices.elementService, mock(IObjectSearchService.class)), moveService);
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
