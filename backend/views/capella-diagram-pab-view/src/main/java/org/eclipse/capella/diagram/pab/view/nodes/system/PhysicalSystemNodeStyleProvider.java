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

import java.util.Objects;

import org.eclipse.capella.diagram.pab.view.PABViewConstants;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;

/**
 * Provide style for the root Physical System node.
 *
 * @author tbezierslafosse
 */
public class PhysicalSystemNodeStyleProvider {

    private final DiagramBuilders diagramBuilderHelper;

    private final IColorProvider colorProvider;

    public PhysicalSystemNodeStyleProvider(IColorProvider colorProvider) {
        this.diagramBuilderHelper = new DiagramBuilders();
        this.colorProvider = Objects.requireNonNull(colorProvider);
    }

    public NodeStyleDescription createNodeStyle() {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .background(this.colorProvider.getColor(PABViewConstants.SYSTEM_BACKGROUND_COLOR))
                .borderColor(this.colorProvider.getColor(PABViewConstants.SYSTEM_BORDER_COLOR))
                .borderRadius(0)
                .borderSize(2)
                .build();
    }
}
