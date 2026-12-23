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

package org.eclipse.capella.diagram.pab.view.nodes.component;

import org.eclipse.capella.common.view.diagram.nodes.AbstractNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.diagram.UserResizableDirection;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.SysMLMetamodelHelper;

/**
 * Node description for Node Physical Components in PAB.
 *
 * @author tbezierslafosse
 */
public class PhysicalComponentNodeDescriptionProvider extends AbstractNodeDescriptionProvider {

    public static final String NODE_DESCRIPTION_NAME = "PhysicalComponentNodeDescription";

    private static final String COMPONENT_DEFAULT_WIDTH = "180";

    private static final String COMPONENT_DEFAULT_HEIGHT = "70";

    public PhysicalComponentNodeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public NodeDescription create() {
        return this.diagramBuilderHelper.newNodeDescription()
                .name(NODE_DESCRIPTION_NAME)
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getPartUsage()))
                .semanticCandidatesExpression(ServiceMethod.of1(PABDiagramSemanticCandidatesService::getPhysicalComponentCandidates).aqlSelf(DiagramContext.DIAGRAM_CONTEXT))
                .synchronizationPolicy(SynchronizationPolicy.UNSYNCHRONIZED)
                .defaultWidthExpression(COMPONENT_DEFAULT_WIDTH)
                .defaultHeightExpression(COMPONENT_DEFAULT_HEIGHT)
                .collapsible(true)
                .userResizable(UserResizableDirection.BOTH)
                .insideLabel(new PhysicalComponentLabelProvider(this.colorProvider).createInsideLabelDescription())
                .style(new PhysicalComponentNodeStyleProvider(this.colorProvider).createNodeStyle())
                .conditionalStyles(new PhysicalComponentConditionalStyleProvider(this.colorProvider).createActorConditionalStyle())
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        cache.getNodeDescription(NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            diagramDescription.getNodeDescriptions().add(nodeDescription);
            nodeDescription.getReusedChildNodeDescriptions().add(nodeDescription);
            cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription.getReusedChildNodeDescriptions()::add);
            cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription.getReusedChildNodeDescriptions()::add);
            cache.getNodeDescription(ComponentPortNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription.getBorderNodesDescriptions()::add);
            nodeDescription.setPalette(new PhysicalComponentPaletteProvider().createNodePalette(cache));
            nodeDescription.getEdgeTools().addAll(this.edgeToolConverter.convertToEdgeToolsWithPalette(new PhysicalComponentPaletteProvider().createEdgeTools(cache)));
        });
    }
}
