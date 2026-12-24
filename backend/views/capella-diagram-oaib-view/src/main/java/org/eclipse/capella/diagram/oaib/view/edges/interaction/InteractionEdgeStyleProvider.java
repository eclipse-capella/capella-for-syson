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

import java.util.Objects;

import org.eclipse.capella.diagram.oaib.view.OAIBViewConstants;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.ArrowStyle;
import org.eclipse.sirius.components.view.diagram.ConditionalEdgeStyle;
import org.eclipse.sirius.components.view.diagram.EdgeStyle;
import org.eclipse.sirius.components.view.diagram.LineStyle;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.ViewConstants;

/**
 * Provides the style of OAIB Interaction edges.
 *
 * @author tbezierslafosse
 */
public class InteractionEdgeStyleProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final IColorProvider colorProvider;

    public InteractionEdgeStyleProvider(IColorProvider colorProvider) {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.colorProvider = Objects.requireNonNull(colorProvider);
    }

    public EdgeStyle createEdgeStyle() {
        return this.diagramBuilderHelper.newEdgeStyle()
                .fontSize(8)
                .borderSize(0)
                .color(this.colorProvider.getColor(OAIBViewConstants.INTERACTION_COLOR))
                .edgeWidth(2)
                .lineStyle(LineStyle.SOLID)
                .showIcon(true)
                .labelIcon("/icons/full/obj16/OperationalInteraction.svg")
                .sourceArrowStyle(ArrowStyle.NONE)
                .targetArrowStyle(ArrowStyle.INPUT_FILL_CLOSED_ARROW)
                .build();
    }

    public ConditionalEdgeStyle[] createConditionalEdgeStyles() {
        return new ConditionalEdgeStyle[] { this.createSeveralOperationalProcessesConditionalEdgeStyle(), this.createOperationalProcessConditionalEdgeStyle(0),
                this.createOperationalProcessConditionalEdgeStyle(1), this.createOperationalProcessConditionalEdgeStyle(2) };
    }

    private ConditionalEdgeStyle createSeveralOperationalProcessesConditionalEdgeStyle() {
        return this.diagramBuilderHelper.newConditionalEdgeStyle()
                .condition(ServiceMethod.<TransverseRepresentationQueryService, FlowUsage, IEditingContext, DiagramContext> of2(TransverseRepresentationQueryService::getImpliedInFunctionalChainIndex)
                        .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT) + " = 99")
                .edgeWidth(3)
                .fontSize(8)
                .borderSize(0)
                .color(this.colorProvider.getColor(ViewConstants.DEFAULT_EDGE_COLOR))
                .lineStyle(LineStyle.SOLID)
                .showIcon(true)
                .labelIcon("/icons/full/obj16/OperationalInteraction.svg")
                .sourceArrowStyle(ArrowStyle.NONE)
                .targetArrowStyle(ArrowStyle.INPUT_FILL_CLOSED_ARROW)
                .build();
    }

    private ConditionalEdgeStyle createOperationalProcessConditionalEdgeStyle(int index) {
        return this.diagramBuilderHelper.newConditionalEdgeStyle()
                .condition(ServiceMethod.<TransverseRepresentationQueryService, FlowUsage, IEditingContext, DiagramContext> of2(TransverseRepresentationQueryService::getImpliedInFunctionalChainIndex)
                        .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT) + " = " + index)
                .edgeWidth(3)
                .fontSize(8)
                .borderSize(0)
                .color(this.colorProvider.getColor(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR + "_" + index))
                .lineStyle(LineStyle.SOLID)
                .showIcon(true)
                .labelIcon("/icons/full/obj16/OperationalInteraction.svg")
                .sourceArrowStyle(ArrowStyle.NONE)
                .targetArrowStyle(ArrowStyle.INPUT_FILL_CLOSED_ARROW)
                .build();
    }
}
