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

package org.eclipse.capella.diagram.sab.view;

import org.eclipse.capella.diagram.sab.view.nodes.functionalchain.FunctionalChainToolProvider;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.diagram.GroupPalette;

/**
 * Provides the group palette of the SAB diagram.
 *
 * @author gdaniel
 */
public class SABGroupPaletteProvider {

    private final DiagramBuilders diagramBuilders;

    public SABGroupPaletteProvider() {
        this.diagramBuilders = new DiagramBuilders();
    }

    public GroupPalette createGroupPalette(IViewDiagramElementFinder cache) {
        return this.diagramBuilders.newGroupPalette()
                .nodeTools(new FunctionalChainToolProvider().createNewFunctionalChainFromSelectionNodeTool(cache))
                .build();
    }
}
