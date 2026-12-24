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

import java.util.Objects;

import org.eclipse.capella.diagram.oaib.view.OAIBViewConstants;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.ConditionalNodeStyle;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides styles for OAIB Operational Activity nodes.
 *
 * @author tbezierslafosse
 */
public class OperationalActivityNodeStyleProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final IColorProvider colorProvider;

    public OperationalActivityNodeStyleProvider(IColorProvider colorProvider) {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.colorProvider = Objects.requireNonNull(colorProvider);
    }

    public NodeStyleDescription createNodeStyle() {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .background(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BACKGROUND_COLOR))
                .borderColor(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BORDER_COLOR))
                .borderRadius(8)
                .borderSize(2)
                .build();
    }

    public ConditionalNodeStyle createSeveralProcessImpliedInConditionalNodeStyle() {
        return this.diagramBuilderHelper.newConditionalNodeStyle()
                .condition(
                        ServiceMethod.<TransverseRepresentationQueryService, ActionUsage, IEditingContext, DiagramContext> of2(TransverseRepresentationQueryService::getImpliedInFunctionalChainIndex)
                        .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT) + " = 99")
                .style(this.createOperationalProcessActivityNodeStyle(OAIBViewConstants.ACTIVITY_BORDER_COLOR))
                .build();
    }

    public ConditionalNodeStyle createProcessImpliedInConditionalNodeStyle(int index) {
        return this.diagramBuilderHelper.newConditionalNodeStyle()
                .condition(
                        ServiceMethod.<TransverseRepresentationQueryService, ActionUsage, IEditingContext, DiagramContext> of2(TransverseRepresentationQueryService::getImpliedInFunctionalChainIndex)
                        .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT) + " = " + index)
                .style(this.createOperationalProcessActivityNodeStyle(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR + "_" + index))
                .build();
    }

    public NodeStyleDescription createOperationalProcessActivityNodeStyle(String color) {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .background(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BACKGROUND_COLOR))
                .borderColor(this.colorProvider.getColor(color))
                .borderRadius(8)
                .borderSize(4)
                .build();
    }

    public ConditionalNodeStyle[] createConditionalNodeStyles() {
        return new ConditionalNodeStyle[] { this.createSeveralProcessImpliedInConditionalNodeStyle(), this.createProcessImpliedInConditionalNodeStyle(0),
                this.createProcessImpliedInConditionalNodeStyle(1),
                this.createProcessImpliedInConditionalNodeStyle(2) };
    }
}
