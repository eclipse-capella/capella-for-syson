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
package org.eclipse.capella.diagram.oaib.view.edges.interaction;

import org.eclipse.capella.common.view.diagram.edges.AbstractEdgeDescriptionProvider;
import org.eclipse.capella.diagram.oaib.view.nodes.activity.OperationalActivityNodeDescriptionProvider;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.EdgeDescription;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.SysMLMetamodelHelper;

/**
 * Provides synchronized Interaction edges between OAIB Operational Activities.
 *
 * @author tbezierslafosse
 */
public class InteractionEdgeDescriptionProvider extends AbstractEdgeDescriptionProvider {

    public static final String EDGE_DESCRIPTION_NAME = "OAIBInteractionEdgeDescription";

    public InteractionEdgeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public EdgeDescription create() {
        var styleProvider = new InteractionEdgeStyleProvider(this.colorProvider);
        return this.diagramBuilderHelper.newEdgeDescription()
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getFlowUsage()))
                .isDomainBasedEdge(true)
                .name(EDGE_DESCRIPTION_NAME)
                .semanticCandidatesExpression(ServiceMethod.of0(CommonQueryService::getFunctionalExchanges).aqlSelf())
                .sourceExpression(ServiceMethod.of0(CommonQueryService::getFunctionalExchangeSourceFunction).aqlSelf())
                .style(styleProvider.createEdgeStyle())
                .conditionalStyles(styleProvider.createConditionalEdgeStyles())
                .synchronizationPolicy(SynchronizationPolicy.SYNCHRONIZED)
                .targetExpression(ServiceMethod.of0(CommonQueryService::getFunctionalExchangeTargetFunction).aqlSelf())
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        cache.getEdgeDescription(EDGE_DESCRIPTION_NAME).ifPresent(edgeDescription -> {
            edgeDescription.setPalette(new InteractionPaletteProvider().createEdgePalette(cache));
            diagramDescription.getEdgeDescriptions().add(edgeDescription);
            cache.getNodeDescription(OperationalActivityNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(activityDescription -> {
                edgeDescription.getSourceDescriptions().add(activityDescription);
                edgeDescription.getTargetDescriptions().add(activityDescription);
            });
        });
    }
}
