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
package org.eclipse.capella.diagram.pab.view.nodes.system;

import org.eclipse.capella.common.view.diagram.nodes.AbstractNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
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
 * Node description for the root Physical System in PAB.
 *
 * @author tbezierslafosse
 */
public class PhysicalSystemNodeDescriptionProvider extends AbstractNodeDescriptionProvider {

    public static final String NODE_DESCRIPTION_NAME = "PhysicalSystemNodeDescription";

    private static final String COMPONENT_DEFAULT_WIDTH = "180";

    private static final String COMPONENT_DEFAULT_HEIGHT = "70";

    public PhysicalSystemNodeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public NodeDescription create() {
        String domainType = SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getPartUsage());
        return this.diagramBuilderHelper.newNodeDescription()
                .collapsible(true)
                .domainType(domainType)
                .insideLabel(new PhysicalSystemLabelProvider(this.colorProvider).createInsideLabelDescription())
                .name(NODE_DESCRIPTION_NAME)
                .defaultHeightExpression(COMPONENT_DEFAULT_HEIGHT)
                .defaultWidthExpression(COMPONENT_DEFAULT_WIDTH)
                .semanticCandidatesExpression(ServiceMethod.of0(PABDiagramSemanticCandidatesService::getPhysicalSystemCandidate).aqlSelf())
                .style(new PhysicalSystemNodeStyleProvider(this.colorProvider).createNodeStyle())
                .userResizable(UserResizableDirection.BOTH)
                .synchronizationPolicy(SynchronizationPolicy.UNSYNCHRONIZED)
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        cache.getNodeDescription(NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            diagramDescription.getNodeDescriptions().add(nodeDescription);
            cache.getNodeDescription(PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME)
                    .ifPresent(nodeDescription.getReusedChildNodeDescriptions()::add);
            cache.getNodeDescription(BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME)
                    .ifPresent(nodeDescription.getReusedChildNodeDescriptions()::add);
            cache.getNodeDescription(ComponentPortNodeDescriptionProvider.NODE_DESCRIPTION_NAME)
                    .ifPresent(nodeDescription.getReusedBorderNodeDescriptions()::add);
            cache.getNodeDescription(FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME)
                    .ifPresent(nodeDescription.getReusedChildNodeDescriptions()::add);
            PhysicalSystemPaletteProvider physicalSystemPaletteProvider = new PhysicalSystemPaletteProvider();
            nodeDescription.setPalette(physicalSystemPaletteProvider.createNodePalette(cache));
        });
    }
}
