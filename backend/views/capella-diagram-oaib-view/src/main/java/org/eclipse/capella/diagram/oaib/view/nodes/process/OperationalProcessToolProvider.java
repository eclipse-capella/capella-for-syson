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
package org.eclipse.capella.diagram.oaib.view.nodes.process;

import org.eclipse.capella.diagram.oaib.view.services.OAIBDiagramCreationService;
import org.eclipse.capella.diagram.oaib.view.services.OAIBDiagramSemanticCandidatesService;
import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.sirius.components.collaborative.diagrams.variables.DiagramVariables;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DialogDescription;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.diagram.SelectionDialogTreeDescription;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the Operational Process creation tool of an OAIB diagram.
 *
 * @author tbezierslafosse
 */
public class OperationalProcessToolProvider {

    private static final String NEW_ELEMENT = "newElement";

    private final ViewBuilders viewBuilders;

    private final DiagramBuilders diagramBuilders;

    public OperationalProcessToolProvider() {
        this.viewBuilders = new ViewBuilders();
        this.diagramBuilders = new DiagramBuilders();
    }

    public NodeTool createNewOperationalProcessNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Operational Process")
                .iconURLsExpression("/icons/full/obj16/OperationalProcess.svg")
                .dialogDescription(this.createInteractionsDialogDescription());

        cache.getNodeDescription(OperationalProcessNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> nodeToolBuilder.body(
                this.viewBuilders.newLet()
                        .variableName(NEW_ELEMENT)
                        .valueExpression(ServiceMethod.of1(OAMutationService::createOperationalProcessOA).aqlSelf("selectedObjects"))
                        .children(this.viewBuilders.newChangeContext()
                                .expression(AQLConstants.AQL + NEW_ELEMENT)
                            .children(this.diagramBuilders.newCreateView()
                                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                                    .elementDescription(nodeDescription)
                                    .parentViewExpression("aql:selectedNode")
                                    .semanticElementExpression(AQLConstants.AQL_SELF)
                                    .variableName("newInstanceView")
                                    .build())
                            .build())
                        .build()));
        return nodeToolBuilder.build();
    }

    public NodeTool createNewOperationalProcessFromEdgeNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Operational Process")
                .iconURLsExpression("/icons/full/obj16/OperationalProcess.svg")
                .preconditionExpression(ServiceMethod.of0(OAIBDiagramCreationService::canCreateOperationalProcessOnEdgeSelection).aqlSelf());
        cache.getNodeDescription(OperationalProcessNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            nodeToolBuilder.body(this.viewBuilders.newLet()
                    .variableName(NEW_ELEMENT)
                    .valueExpression(
                            ServiceMethod.of2(OAIBDiagramCreationService::createOperationalProcessOnEdgeSelection)
                                    .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramVariables.DIAGRAM_CONTEXT.name()))
                    .children(this.viewBuilders.newChangeContext()
                            .expression(AQLConstants.AQL + NEW_ELEMENT)
                        .children(this.diagramBuilders.newCreateView()
                                .containmentKind(NodeContainmentKind.CHILD_NODE)
                                .elementDescription(nodeDescription)
                                .parentViewExpression("aql:null")
                                .semanticElementExpression(AQLConstants.AQL_SELF)
                                .variableName("newInstanceView").build())
                        .build())
                    .build());
        });
        return nodeToolBuilder.build();
    }

    public NodeTool createNewOperationalProcessFromMultiSelectionNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Operational Process")
                .iconURLsExpression("/icons/full/obj16/OperationalProcess.svg")
                .preconditionExpression(ServiceMethod.of0(OAIBDiagramCreationService::canCreateOperationalProcessOnMultiSelection).aqlSelfArrow());
        cache.getNodeDescription(OperationalProcessNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> nodeToolBuilder.body(
                this.viewBuilders.newLet()
                        .variableName(NEW_ELEMENT)
                        .valueExpression(ServiceMethod.of2(OAIBDiagramCreationService::createOperationalProcessOnMultiSelection)
                                .aqlSelfArrow(CoreVariables.EDITING_CONTEXT.name(), DiagramVariables.DIAGRAM_CONTEXT.name()))
                        .children(this.viewBuilders.newChangeContext()
                                .expression(AQLConstants.AQL + NEW_ELEMENT)
                            .children(this.diagramBuilders.newCreateView()
                                    .containmentKind(NodeContainmentKind.CHILD_NODE)
                                    .elementDescription(nodeDescription)
                                    .parentViewExpression("aql:null")
                                    .semanticElementExpression(AQLConstants.AQL_SELF)
                                    .variableName("newInstanceView")
                                    .build())
                            .build())
                        .build()));
        return nodeToolBuilder.build();
    }

    private DialogDescription createInteractionsDialogDescription() {
        return this.diagramBuilders.newSelectionDialogDescription()
                .multiple(true)
                .defaultTitleExpression("Interactions")
                .descriptionExpression("Select the involved Interactions")
                .selectionDialogTreeDescription(this.createDialogTreeDescription())
                .build();
    }

    private SelectionDialogTreeDescription createDialogTreeDescription() {
        return this.diagramBuilders.newSelectionDialogTreeDescription()
                .elementsExpression(ServiceMethod.of0(OAIBDiagramSemanticCandidatesService::getOperationalProcessSelectionDialogCandidates).aqlSelf())
                .isSelectableExpression(AQLConstants.AQL + "true")
                .childrenExpression(null)
                .build();
    }
}
