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
package org.eclipse.capella.diagram.lab.view.edges.functionalexchange;

import java.util.Objects;

import org.eclipse.capella.diagram.lab.view.nodes.functionalchain.FunctionalChainToolProvider;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationReconnectToolServices;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.EdgePalette;
import org.eclipse.sirius.components.view.diagram.EdgeReconnectionTool;
import org.eclipse.sirius.components.view.diagram.SourceEdgeEndReconnectionTool;
import org.eclipse.sirius.components.view.diagram.TargetEdgeEndReconnectionTool;
import org.eclipse.syson.diagram.common.view.DiagramDefaultToolsFactory;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provide Palette for Functional Exchange edge.
 *
 * @author fbarbin
 */
public class FunctionalExchangePaletteProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final ViewBuilders viewBuilderHelper;

    private final DiagramDefaultToolsFactory diagramDefaultToolsFactory;

    public FunctionalExchangePaletteProvider(DiagramBuilders diagramBuilderHelper, ViewBuilders viewBuilderHelper) {
        this.diagramBuilderHelper = Objects.requireNonNull(diagramBuilderHelper);
        this.viewBuilderHelper = Objects.requireNonNull(viewBuilderHelper);
        this.diagramDefaultToolsFactory = new DiagramDefaultToolsFactory();
    }

    public EdgePalette createEdgePalette(IViewDiagramElementFinder cache) {
        var deleteTool = this.diagramBuilderHelper.newDeleteTool()
                .name("Delete from Model")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of0(CommonDeletionService::delete).aqlSelf())
                        .build());
        var labelEditTool = this.diagramBuilderHelper.newLabelEditTool()
                .name("Edit")
                .initialDirectEditLabelExpression(ServiceMethod.<DiagramQueryLabelService, Element>of0(DiagramQueryLabelService::getDefaultInitialDirectEditLabel).aqlSelf())
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of1(DiagramMutationLabelService::editEdgeCenterLabel).aqlSelf("newLabel"))
                        .build());

        return this.diagramBuilderHelper.newEdgePalette()
                .deleteTool(deleteTool.build())
                .centerLabelEditTool(labelEditTool.build())
                .edgeReconnectionTools(this.createEdgeReconnectionTool())
                .toolSections(this.diagramDefaultToolsFactory.createDefaultHideRevealEdgeToolSection())
                .nodeTools(new FunctionalChainToolProvider().createNewFunctionalChainFromEdgeNodeTool(cache))
                .build();
    }

    private EdgeReconnectionTool[] createEdgeReconnectionTool() {

        SourceEdgeEndReconnectionTool sourceEdgeEndReconnectionTool = this.diagramBuilderHelper.newSourceEdgeEndReconnectionTool()
                .name("FunctionalExchangeSourceReconnectionTool")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of6(TransverseRepresentationReconnectToolServices::reconnectFunctionalExchangeSource)
                                .aql(
                                        AQLConstants.EDGE_SEMANTIC_ELEMENT,
                                        AQLConstants.SEMANTIC_RECONNECTION_TARGET,
                                        AQLConstants.SEMANTIC_RECONNECTION_SOURCE,
                                        AQLConstants.RECONNECTION_TARGET_VIEW,
                                        AQLConstants.OTHER_END,
                                        IEditingContext.EDITING_CONTEXT,
                                        AQLConstants.DIAGRAM))
                        .build())
                .build();

        TargetEdgeEndReconnectionTool targetEdgeEndReconnectionTool = this.diagramBuilderHelper.newTargetEdgeEndReconnectionTool()
                .name("FunctionalExchangeTargetReconnectionTool")
                .body(this.viewBuilderHelper.newChangeContext()
                        .expression(ServiceMethod.of6(TransverseRepresentationReconnectToolServices::reconnectFunctionalExchangeTarget)
                                .aql(
                                        AQLConstants.EDGE_SEMANTIC_ELEMENT,
                                        AQLConstants.SEMANTIC_RECONNECTION_TARGET,
                                        AQLConstants.SEMANTIC_RECONNECTION_SOURCE,
                                        AQLConstants.OTHER_END,
                                        AQLConstants.RECONNECTION_TARGET_VIEW,
                                        IEditingContext.EDITING_CONTEXT,
                                        AQLConstants.DIAGRAM))
                        .build())
                .build();

        return new EdgeReconnectionTool[] { sourceEdgeEndReconnectionTool, targetEdgeEndReconnectionTool };
    }

}
