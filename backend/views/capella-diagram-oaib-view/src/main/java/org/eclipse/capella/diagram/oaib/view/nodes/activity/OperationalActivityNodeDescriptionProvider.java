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
package org.eclipse.capella.diagram.oaib.view.nodes.activity;

import java.util.List;

import org.eclipse.capella.common.view.diagram.AllConnectedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.common.view.diagram.nodes.AbstractNodeDescriptionProvider;
import org.eclipse.capella.diagram.oaib.view.OAIBViewConstants;
import org.eclipse.capella.diagram.oaib.view.edges.interaction.InteractionToolProvider;
import org.eclipse.capella.diagram.oaib.view.services.OAIBDiagramSemanticCandidatesService;
import org.eclipse.capella.model.services.operational.analysis.OARepresentationDropServices;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.DropNodeTool;
import org.eclipse.sirius.components.view.diagram.InsideLabelPosition;
import org.eclipse.sirius.components.view.diagram.LabelOverflowStrategy;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.diagram.UserResizableDirection;
import org.eclipse.sirius.components.view.emf.diagram.ViewDiagramDescriptionConverter;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.SysMLMetamodelHelper;

/**
 * Describes explicitly revealed Operational Activities in OAIB diagrams.
 *
 * @author tbezierslafosse
 */
public class OperationalActivityNodeDescriptionProvider extends AbstractNodeDescriptionProvider {

    public static final String NODE_DESCRIPTION_NAME = "OAIBOperationalActivityNodeDescription";

    public OperationalActivityNodeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public NodeDescription create() {
        return this.diagramBuilderHelper.newNodeDescription()
                .name(NODE_DESCRIPTION_NAME)
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getActionUsage()))
                .semanticCandidatesExpression(ServiceMethod.of1(OAIBDiagramSemanticCandidatesService::getOperationalActivityCandidates).aqlSelf(DiagramContext.DIAGRAM_CONTEXT))
                .synchronizationPolicy(SynchronizationPolicy.UNSYNCHRONIZED)
                .collapsible(true)
                .userResizable(UserResizableDirection.BOTH)
                .insideLabel(this.diagramBuilderHelper.newInsideLabelDescription()
                        .labelExpression("aql:self.name")
                        .overflowStrategy(LabelOverflowStrategy.WRAP)
                        .position(InsideLabelPosition.TOP_CENTER)
                        .style(this.diagramBuilderHelper.newInsideLabelStyle()
                                .borderSize(0)
                                .labelColor(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_LABEL_COLOR))
                                .showIconExpression("aql:true")
                                .labelIcon("/icons/full/obj16/OperationalActivity.svg")
                                .withHeader(true)
                                .fontSize(12)
                                .build())
                        .build())
                .style(this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                        .background(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BACKGROUND_COLOR))
                        .borderColor(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BORDER_COLOR))
                        .borderSize(2)
                        .borderRadius(8)
                        .build())
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        cache.getNodeDescription(NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            diagramDescription.getNodeDescriptions().add(nodeDescription);
            nodeDescription.getReusedChildNodeDescriptions().add(nodeDescription);
            nodeDescription.setPalette(this.diagramBuilderHelper.newNodePalette()
                    .deleteTool(this.diagramBuilderHelper.newDeleteTool()
                            .name("Delete from Model")
                            .body(this.viewBuilderHelper.newChangeContext()
                                    .expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf())
                                    .build())
                            .build())
                    .labelEditTool(this.diagramBuilderHelper.newLabelEditTool()
                            .name("Edit")
                            .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                            .body(this.viewBuilderHelper.newChangeContext()
                                    .expression(ServiceMethod.of1(DiagramMutationLabelService::directEditNode).aqlSelf("newLabel"))
                                    .build())
                            .build())
                    .toolSections(this.createRelatedElementsToolSection())
                    .quickAccessTools(this.nodeDeleteFromDiagramToolProvider.getDeleteFromDiagramTool())
                    .dropNodeTool(this.createDropFromDiagramTool(cache))
                    .nodeTools(new OperationalActivityToolProvider(this.viewBuilderHelper, this.diagramBuilderHelper).createNewOperationalActivityNodeTool(cache))
                    .build());
            nodeDescription.getEdgeTools().addAll(this.edgeToolConverter.convertToEdgeToolsWithPalette(
                    List.of(new InteractionToolProvider(this.viewBuilderHelper, this.diagramBuilderHelper).createNewInteractionTool(cache))));
        });
    }

    private NodeToolSection createRelatedElementsToolSection() {
        NodeToolSection nodeToolSection = new RelatedElementsToolSectionProvider().createNodeToolSection();
        AllContainedElementsToolProvider allContainedElementsToolProvider = new AllContainedElementsToolProvider();
        nodeToolSection.getNodeTools().add(allContainedElementsToolProvider.createContainedElementsTool());
        nodeToolSection.getNodeTools().add(allContainedElementsToolProvider.createRecursiveContainedElementsTool());
        nodeToolSection.getNodeTools().add(new AllConnectedElementsToolProvider().createConnectedElementsTool());
        return nodeToolSection;
    }

    private DropNodeTool createDropFromDiagramTool(IViewDiagramElementFinder cache) {
        var tool = this.diagramBuilderHelper.newDropNodeTool()
                .name("Drop from Diagram")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of6(OARepresentationDropServices::dropIntoOAIBActivity)
                                .aql("droppedElement", "droppedNode", "targetElement", "targetNode", IEditingContext.EDITING_CONTEXT,
                                        DiagramContext.DIAGRAM_CONTEXT, ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE))
                        .build());
        cache.getNodeDescription(NODE_DESCRIPTION_NAME).ifPresent(tool::acceptedNodeTypes);
        return tool.build();
    }
}
