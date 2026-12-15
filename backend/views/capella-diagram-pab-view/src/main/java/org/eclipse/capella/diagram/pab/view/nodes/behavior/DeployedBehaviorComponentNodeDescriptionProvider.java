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

package org.eclipse.capella.diagram.pab.view.nodes.behavior;

import org.eclipse.capella.common.view.diagram.nodes.AbstractNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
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
 * Node description for deployed Behavior Components in PAB.
 *
 * @author tbezierslafosse
 */
public class DeployedBehaviorComponentNodeDescriptionProvider extends AbstractNodeDescriptionProvider {

    public static final String NODE_DESCRIPTION_NAME = "DeployedBehaviorComponentNodeDescription";

    private static final String COMPONENT_DEFAULT_WIDTH = "180";

    private static final String COMPONENT_DEFAULT_HEIGHT = "70";

    public DeployedBehaviorComponentNodeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public NodeDescription create() {
        return this.diagramBuilderHelper.newNodeDescription()
                .name(NODE_DESCRIPTION_NAME)
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getPartUsage()))
                .semanticCandidatesExpression(ServiceMethod.of0(PABDiagramSemanticCandidatesService::getDeployedBehaviorComponentCandidates).aqlSelf())
                .synchronizationPolicy(SynchronizationPolicy.UNSYNCHRONIZED)
                .defaultWidthExpression(COMPONENT_DEFAULT_WIDTH)
                .defaultHeightExpression(COMPONENT_DEFAULT_HEIGHT)
                .collapsible(true)
                .userResizable(UserResizableDirection.BOTH)
                .insideLabel(new BehaviorComponentLabelProvider(this.diagramBuilderHelper, this.colorProvider).createDeployedInsideLabelDescription())
                .style(new BehaviorComponentNodeStyleProvider(this.diagramBuilderHelper, this.colorProvider).createDeployedNodeStyle())
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        var node = cache.getNodeDescription(NODE_DESCRIPTION_NAME).orElseThrow();
        var component = cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).orElseThrow();
        component.getChildrenDescriptions().add(node);
        node.getReusedChildNodeDescriptions().add(component);
        node.getReusedChildNodeDescriptions().add(node);
        cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(node.getReusedChildNodeDescriptions()::add);
        node.setPalette(new BehaviorComponentPaletteProvider().createNodePalette(cache));
    }
}
