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

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.DiagramStyle;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.components.NodeContainmentKind;
import org.eclipse.sirius.components.diagrams.layoutdata.DiagramLayoutData;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.junit.jupiter.api.Test;

/**
 * Tests for SAB drop services.
 *
 * @author mbats
 * @author tbezierslafosse
 */
public class SARepresentationDropServicesTests extends AbstractSemanticTests {

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonDeletionService commonDeletionService = new CommonDeletionService();

    @Test
    public void createFunctionalExchangeWhenDroppedShouldRevealDependenciesInSpecificationOrder() {
        var structurePackage = this.getSystemAnalysisStructurePackage();
        var system = this.getSystem(structurePackage);
        var sourceFunction = this.commonCreationService.createFunction(system);
        var targetFunction = this.commonCreationService.createFunction(system);

        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(sourceFunction, targetFunction);
        var sourcePort = new CommonQueryService().getFunctionalExchangeSource(functionalExchange);
        var targetPort = new CommonQueryService().getFunctionalExchangeTarget(functionalExchange);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext(structurePackage);

        new SARepresentationDropServices(diagramServices.elementService, diagramServices.exposeService, mock(DiagramRepresentationDropService.class),
                diagramServices.viewService)
                .dropIntoDiagramFromExplorer(functionalExchange, null, null, diagramContext, Map.of());

        assertEquals(List.of(system, sourceFunction, targetFunction, sourcePort, targetPort, functionalExchange), diagramServices.createdElements);
        assertEquals(List.of(NodeContainmentKind.CHILD_NODE, NodeContainmentKind.CHILD_NODE, NodeContainmentKind.CHILD_NODE, NodeContainmentKind.BORDER_NODE,
                NodeContainmentKind.BORDER_NODE, NodeContainmentKind.CHILD_NODE), diagramServices.containmentKinds);
    }

    @Test
    public void createFunctionalExchangeWhenDroppedWithAnUnallocatedEndpointShouldNotCreatePartialViews() {
        var structurePackage = this.getSystemAnalysisStructurePackage();
        var system = this.getSystem(structurePackage);
        var sourceFunction = this.commonCreationService.createFunction(system);
        var targetFunction = this.commonCreationService.createFunction(system);
        this.commonDeletionService.delete(new CommonQueryService().getFunctionAllocation(targetFunction).orElseThrow());

        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(sourceFunction, targetFunction);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext(structurePackage);

        new SARepresentationDropServices(diagramServices.elementService, diagramServices.exposeService, mock(DiagramRepresentationDropService.class),
                diagramServices.viewService)
                .dropIntoDiagramFromExplorer(functionalExchange, null, null, diagramContext, Map.of());

        assertEquals(List.of(), diagramServices.createdElements);
        assertEquals(List.of(), diagramContext.viewCreationRequests());
    }

    @Test
    public void createFunctionalExchangeWhenDroppedTwiceShouldReuseAlreadyRequestedDependencies() {
        var structurePackage = this.getSystemAnalysisStructurePackage();
        var system = this.getSystem(structurePackage);
        var sourceFunction = this.commonCreationService.createFunction(system);
        var targetFunction = this.commonCreationService.createFunction(system);

        FlowUsage functionalExchange = this.commonCreationService.createFunctionalExchange(sourceFunction, targetFunction);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext(structurePackage);
        new SARepresentationDropServices(diagramServices.elementService, diagramServices.exposeService, mock(DiagramRepresentationDropService.class),
                diagramServices.viewService)
                .dropIntoDiagramFromExplorer(functionalExchange, null, null, diagramContext, Map.of());
        diagramServices.createdElements.clear();
        diagramServices.containmentKinds.clear();

        new SARepresentationDropServices(diagramServices.elementService, diagramServices.exposeService, mock(DiagramRepresentationDropService.class),
                diagramServices.viewService)
                .dropIntoDiagramFromExplorer(functionalExchange, null, null, diagramContext, Map.of());

        assertEquals(List.of(functionalExchange), diagramServices.createdElements);
    }

    @Test
    public void createRequirementWhenDroppedShouldCreateOnlyRequirementView() {
        var structurePackage = this.getSystemAnalysisStructurePackage();
        RequirementUsage requirement = this.commonCreationService.createRequirement(structurePackage);
        var diagramServices = new RecordingDiagramServices();
        var diagramContext = this.createDiagramContext(structurePackage);

        new SARepresentationDropServices(diagramServices.elementService, diagramServices.exposeService, mock(DiagramRepresentationDropService.class),
                diagramServices.viewService)
                .dropIntoDiagramFromExplorer(requirement, null, null, diagramContext, Map.of());

        assertEquals(List.of(requirement), diagramServices.createdElements);
        assertEquals(List.of(NodeContainmentKind.CHILD_NODE), diagramServices.containmentKinds);
    }

    private DiagramContext createDiagramContext(Package structurePackage) {
        var diagramLayoutData = new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false);
        return new DiagramContext(Diagram.newDiagram("diagram").targetObjectId(structurePackage.getElementId()).descriptionId("diagramDescription")
                .nodes(List.of())
                .edges(List.of())
                .style(DiagramStyle.newDiagramStyle().build())
                .layoutData(diagramLayoutData).build());
    }

    private Package getSystemAnalysisStructurePackage() {
        return this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
    }

    private PartUsage getSystem(Package structurePackage) {
        return structurePackage.getOwnedElement().stream()
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(partUsage -> "system".equals(partUsage.getDeclaredName()))
                .findFirst()
                .orElseThrow();
    }

    /**
     * Records requested diagram mutations.
     */
    private static final class RecordingDiagramServices {

        private final List<Element> createdElements = new ArrayList<>();

        private final List<NodeContainmentKind> containmentKinds = new ArrayList<>();

        private final DiagramMutationElementService elementService = mock(DiagramMutationElementService.class);

        private final DiagramMutationExposeService exposeService = mock(DiagramMutationExposeService.class);

        private final IIdentityService identityService = mock(IIdentityService.class);

        private final IDiagramViewService viewService = new DiagramViewService(this.identityService, this.elementService, mock(IObjectSearchService.class));

        private RecordingDiagramServices() {
            when(this.identityService.getId(any(Element.class))).thenAnswer(invocation -> ((Element) invocation.getArgument(0)).getElementId());
            when(this.elementService.getChildNodeDescriptionIdForRendering(any(), any(), any(), any(), any())).thenReturn(Optional.of("description"));
            doAnswer(invocation -> this.recordView(invocation.getArgument(0), invocation.getArgument(2), NodeContainmentKind.CHILD_NODE))
                    .when(this.elementService).createView(any(Element.class), any(), any(DiagramContext.class), any(), any());
            doAnswer(invocation -> this.recordView(invocation.getArgument(0), invocation.getArgument(4), invocation.getArgument(5)))
                    .when(this.elementService).createView(any(Element.class), any(String.class), any(String.class), any(), any(DiagramContext.class), any(NodeContainmentKind.class));
            when(this.elementService.getBorderNodeDescriptionIdForRendering(any(Element.class), any(), any(DiagramContext.class), any(), any()))
                    .thenReturn(Optional.of("borderDescription"));
            doAnswer(invocation -> this.recordExposure(invocation.getArgument(0))).when(this.exposeService)
                    .expose(any(Element.class), any(), any(DiagramContext.class), any(), any());
        }

        private ViewCreationRequest recordView(Element element, DiagramContext diagramContext, NodeContainmentKind containmentKind) {
            this.createdElements.add(element);
            this.containmentKinds.add(containmentKind);
            ViewCreationRequest request = ViewCreationRequest.newViewCreationRequest()
                    .parentElementId("diagram")
                    .descriptionId("description")
                    .targetObjectId(element.getElementId())
                    .containmentKind(containmentKind)
                    .build();
            diagramContext.viewCreationRequests().add(request);
            return request;
        }

        private Element recordExposure(Element element) {
            this.createdElements.add(element);
            this.containmentKinds.add(NodeContainmentKind.CHILD_NODE);
            return element;
        }
    }
}
