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
package org.eclipse.capella.diagram.sdfb.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.eclipse.capella.common.view.diagram.services.DiagramViewService;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramGraphicalDropService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonMoveService;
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
 * Tests the SDFB graphical drop services.
 *
 * @author gdaniel
 */
public class SDFBDiagramGraphicalDropServiceTests extends AbstractSemanticTests {

    private static final String DIAGRAM_TARGET_ID = "diagram-target";

    private static final String PARENT_NODE_ID = "parent-node";

    private static final String TARGET_NODE_ID = "target-node";

    private final CommonCreationService commonCreationService = new CommonCreationService();

    @Test
    public void moveSemanticElementRootFunctionWhenDroppedOnSDFBFunctionShouldPreserveOwner() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var originalOwner = rootFunction.getOwner();
        var targetFunction = this.commonCreationService.createFunction(rootFunction);
        var targetNode = this.createNode(targetFunction.getElementId(), TARGET_NODE_ID);

        this.createDropService().dropIntoFunction(rootFunction, this.createNode(rootFunction.getElementId(), "root-function-node"), targetFunction, targetNode,
                null, this.createDiagramContext(DIAGRAM_TARGET_ID, targetNode), Map.of());

        assertEquals(originalOwner, rootFunction.getOwner());
    }

    @Test
    public void moveSemanticElementFunctionWhenDroppedOnSDFBFunctionShouldUpdateParent() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var function = this.commonCreationService.createFunction(rootFunction);
        var targetFunction = this.commonCreationService.createFunction(rootFunction);
        var functionNode = this.createNode(function.getElementId(), "function-node");
        var targetNode = this.createNode(targetFunction.getElementId(), TARGET_NODE_ID);

        this.createDropService().dropIntoFunction(function, functionNode, targetFunction, targetNode,
                null, this.createDiagramContext(DIAGRAM_TARGET_ID, targetNode, functionNode), Map.of());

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

        this.createDropService().dropIntoFunction(function, functionNode, contextFunction, null, null, diagramContext, Map.of());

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

        this.createDropService().dropIntoFunction(function, functionNode, contextFunction, null, null, diagramContext, Map.of());

        assertEquals(contextFunction, function.getOwner());
    }

    private SDFBDiagramGraphicalDropService createDropService() {
        var diagramServices = new RecordingDiagramServices();
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new SDFBDiagramGraphicalDropService(new DiagramViewService(identity, diagramServices.elementService, mock(IObjectSearchService.class)), moveService);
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
