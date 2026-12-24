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

import java.util.Objects;

import org.eclipse.capella.diagram.oaib.view.OAIBViewConstants;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.ConditionalNodeStyle;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides styles for OAIB Operational Process nodes.
 *
 * @author tbezierslafosse
 */
public class OperationalProcessNodeStyleProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final IColorProvider colorProvider;

    public OperationalProcessNodeStyleProvider(IColorProvider colorProvider) {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.colorProvider = Objects.requireNonNull(colorProvider);
    }

    public NodeStyleDescription createNodeStyle() {
        return this.createOperationalProcessNodeStyle(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR);
    }

    public ConditionalNodeStyle[] createConditionalNodeStyles() {
        return new ConditionalNodeStyle[] { this.createOperationalProcessConditionalNodeStyle(0), this.createOperationalProcessConditionalNodeStyle(1),
                this.createOperationalProcessConditionalNodeStyle(2) };
    }

    private ConditionalNodeStyle createOperationalProcessConditionalNodeStyle(int index) {
        return this.diagramBuilderHelper.newConditionalNodeStyle()
                .condition(ServiceMethod.of2(TransverseRepresentationQueryService::getFunctionalChainIndexInDiagram)
                        .aqlSelf(CoreVariables.EDITING_CONTEXT.name(), DiagramContext.DIAGRAM_CONTEXT) + " = " + index)
                .style(this.createOperationalProcessNodeStyle(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR + "_" + index))
                .build();
    }

    private NodeStyleDescription createOperationalProcessNodeStyle(String color) {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .background(this.colorProvider.getColor(color))
                .borderColor(this.colorProvider.getColor(OAIBViewConstants.ACTIVITY_BORDER_COLOR))
                .borderRadius(0)
                .borderSize(2)
                .build();
    }
}
