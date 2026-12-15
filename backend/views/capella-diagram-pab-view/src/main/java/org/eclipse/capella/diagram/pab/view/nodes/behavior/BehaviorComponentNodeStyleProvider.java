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

import java.util.Objects;

import org.eclipse.capella.diagram.pab.view.PABViewConstants;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;

/**
 * Provides the regular and deployed styles of Behavior Components.
 *
 * @author tbezierslafosse
 */
public class BehaviorComponentNodeStyleProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final IColorProvider colorProvider;

    public BehaviorComponentNodeStyleProvider(DiagramBuilders diagramBuilderHelper, IColorProvider colorProvider) {
        this.diagramBuilderHelper = Objects.requireNonNull(diagramBuilderHelper);
        this.colorProvider = Objects.requireNonNull(colorProvider);
    }

    public NodeStyleDescription createNodeStyle() {
        return this.createStyle(0);
    }

    public NodeStyleDescription createDeployedNodeStyle() {
        return this.createStyle(8);
    }

    private NodeStyleDescription createStyle(int radius) {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .background(this.colorProvider.getColor(PABViewConstants.BEHAVIOR_BACKGROUND_COLOR))
                .borderColor(this.colorProvider.getColor(PABViewConstants.BEHAVIOR_BORDER_COLOR))
                .borderRadius(radius)
                .borderSize(2)
                .build();
    }
}
