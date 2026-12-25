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
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.RequirementUsage;
import org.junit.jupiter.api.Test;

/**
 * Tests for OAB Operational Activity drop behavior.
 *
 * @author tbezierslafosse
 */
public class OARepresentationDropServicesTests extends AbstractSemanticTests {

    private final CommonCreationService commonCreationService = new CommonCreationService();

    @Test
    public void createRequirementViewWhenDroppedFromExplorerInOAIBShouldOnlyCreateView() {
        Package structurePackage = this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement();
        RequirementUsage requirement = this.commonCreationService.createRequirement(structurePackage);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext();

        this.createDropServices(Map.of(), diagramServices)
                .dropIntoDiagramFromExplorer(requirement, diagramContext.diagram(), null, diagramContext, Map.of());

        assertEquals(List.of(requirement), diagramServices.createdElements);
    }

    private OARepresentationDropServices createDropServices(Map<String, Object> objectsById, RecordingDiagramServices diagramServices) {
        IObjectSearchService objectSearchService = (editingContext, objectId) -> Optional.ofNullable(objectsById.get(objectId));
        ISysMLMoveElementService moveService = mock(ISysMLMoveElementService.class);
        when(moveService.moveSemanticElement(any(Element.class), any(Element.class)))
                .thenAnswer(invocation -> new CommonMoveService().moveSemanticElement(invocation.getArgument(0), invocation.getArgument(1)));
        var identity = mock(IIdentityService.class);
        when(identity.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
        return new OARepresentationDropServices(identity, moveService, diagramServices.elementService, objectSearchService, mock(DiagramRepresentationDropService.class),
                new DiagramViewService(identity, diagramServices.elementService));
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
