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
package org.eclipse.capella.diagram.lab.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.DiagramViewService;
import org.eclipse.capella.diagram.lab.view.services.LABDiagramGraphicalDropService;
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
import org.junit.jupiter.api.Test;

/**
 * Tests the LAB graphical drop services.
 *
 * @author gdaniel
 */
public class LABDiagramGraphicalDropServiceTests extends AbstractSemanticTests {

    private static final String ACTIVITY_NODE_ID = "activity-node";

    private static final String PARENT_NODE_ID = "parent-node";

    private static final String TARGET_NODE_ID = "target-node";

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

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

        this.createDropService(services)
                .dropIntoFunction(function, functionNode, parent, parentNode, null, context, Map.of());

        assertEquals(parent, function.getOwner());
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(function));
        assertEquals(Optional.of(target), this.commonQueryService.getAllocatingComponent(child));
        assertEquals(PARENT_NODE_ID, context.viewCreationRequests().getFirst().getParentElementId());
        assertEquals(List.of(ACTIVITY_NODE_ID), context.viewDeletionRequests().stream().map(request -> request.getElementId()).toList());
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
        var drops = new LABDiagramGraphicalDropService(new DiagramViewService(mock(IIdentityService.class), services.elementService, mock(IObjectSearchService.class)), move);

        drops.dropIntoFunction(root, this.createNode(root.getElementId(), ACTIVITY_NODE_ID), target,
                this.createNode(target.getElementId(), TARGET_NODE_ID), null, context, Map.of());

        verifyNoInteractions(move, services.elementService);
        assertEquals(List.of(), context.viewCreationRequests());
        assertEquals(List.of(), context.viewDeletionRequests());
    }

    private LABDiagramGraphicalDropService createDropService(RecordingDiagramServices diagramServices) {
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new LABDiagramGraphicalDropService(new DiagramViewService(identity, diagramServices.elementService, mock(IObjectSearchService.class)), moveService);
    }

    private DiagramContext createDiagramContext(Node... nodes) {
        var diagramLayoutData = new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false);
        return new DiagramContext(Diagram.newDiagram("diagram")
                .targetObjectId("diagram-target")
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

        private final DiagramMutationElementService elementService = mock(DiagramMutationElementService.class);

        private RecordingDiagramServices() {
            when(this.elementService.getParentElementId(any(), any())).thenCallRealMethod();
            doAnswer(invocation -> this.recordView(invocation.getArgument(0), invocation.getArgument(2), invocation.getArgument(3)))
                    .when(this.elementService).createView(any(Element.class), any(), any(DiagramContext.class), any(), any());
        }

        private ViewCreationRequest recordView(Element element, DiagramContext diagramContext, Object parent) {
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
