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
package org.eclipse.capella.diagram.lab.view.nodes.functionalchain;

import java.util.List;

import org.eclipse.capella.diagram.lab.view.services.LABDiagramCreationService;
import org.eclipse.capella.diagram.lab.view.services.LABDiagramSemanticCandidatesService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.sirius.components.collaborative.diagrams.variables.DiagramVariables;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DialogDescription;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.diagram.SelectionDialogTreeDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provide tools to create Functional Chain node.
 *
 * @author fbarbin
 */
public class FunctionalChainToolProvider {

    private static final String NEW_ELEMENT = "newElement";

    protected final ViewBuilders viewBuilders;

    private final DiagramBuilders diagramBuilders;

    public FunctionalChainToolProvider() {
        this.viewBuilders = new ViewBuilders();
        this.diagramBuilders = new DiagramBuilders();
    }

    public NodeTool createNewFunctionalChainNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Functional Chain")
                .iconURLsExpression("/icons/full/obj16/FunctionalChain.svg")
                .dialogDescription(this.createFunctionalExchangesDialogDescription());
        cache.getNodeDescription(FunctionalChainNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            nodeToolBuilder.body(this.viewBuilders.newLet()
                    .variableName(NEW_ELEMENT)
                    .valueExpression(ServiceMethod.<CommonCreationService, Element, List<Object>> of1(CommonCreationService::createFunctionalChain).aqlSelf("selectedObjects"))
                    .children(this.viewBuilders.newChangeContext()
                            .expression(AQLConstants.AQL + NEW_ELEMENT)
                        .children(this.diagramBuilders.newCreateView()
                                .containmentKind(NodeContainmentKind.CHILD_NODE)
                                .elementDescription(nodeDescription)
                                .parentViewExpression("aql:selectedNode")
                                .semanticElementExpression(AQLConstants.AQL_SELF)
                                .variableName("newInstanceView").build())
                        .build())
                    .build());
        });
        return nodeToolBuilder.build();
    }

    public NodeTool createNewFunctionalChainFromEdgeNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Functional Chain")
                .iconURLsExpression("/icons/full/obj16/FunctionalChain.svg")
                .preconditionExpression(ServiceMethod.of0(LABDiagramCreationService::canCreateFunctionalChainOnEdgeSelection).aqlSelf());
        cache.getNodeDescription(FunctionalChainNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            nodeToolBuilder.body(this.viewBuilders.newLet()
                    .variableName(NEW_ELEMENT)
                    .valueExpression(
                            ServiceMethod.of2(LABDiagramCreationService::createFunctionalChainOnEdgeSelection)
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

    public NodeTool createNewFunctionalChainFromSelectionNodeTool(IViewDiagramElementFinder cache) {
        var nodeToolBuilder = this.diagramBuilders.newNodeTool()
                .elementsToSelectExpression(AQLConstants.AQL + NEW_ELEMENT)
                .name("New Functional Chain")
                .iconURLsExpression("/icons/full/obj16/FunctionalChain.svg")
                .preconditionExpression(ServiceMethod.of0(LABDiagramCreationService::canCreateFunctionalChainOnMultiSelection).aqlSelfArrow());
        cache.getNodeDescription(FunctionalChainNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            nodeToolBuilder.body(this.viewBuilders.newLet()
                    .variableName(NEW_ELEMENT)
                    .valueExpression(
                            ServiceMethod.of2(LABDiagramCreationService::createFunctionalChainOnMultiSelection)
                                    .aqlSelfArrow(CoreVariables.EDITING_CONTEXT.name(), DiagramVariables.DIAGRAM_CONTEXT.name()))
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

    private DialogDescription createFunctionalExchangesDialogDescription() {
        return this.diagramBuilders.newSelectionDialogDescription()
                .multiple(true)
                .defaultTitleExpression("Functional Exchanges")
                .descriptionExpression("Select the Functional Exchanges implied in")
                .selectionDialogTreeDescription(this.createDialogTreeDescription())
                .build();
    }

    private SelectionDialogTreeDescription createDialogTreeDescription() {
        return this.diagramBuilders.newSelectionDialogTreeDescription()
                .elementsExpression(ServiceMethod.of0(LABDiagramSemanticCandidatesService::getFunctionalChainSelectionDialogCandidates).aqlSelf())
                .isSelectableExpression(AQLConstants.AQL + "true")
                .childrenExpression(null)
                .build();
    }

}
