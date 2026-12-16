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

package org.eclipse.capella.diagram.pab.view;

import org.eclipse.capella.common.view.diagram.AllContainedElementsToolProvider;
import org.eclipse.capella.common.view.diagram.RelatedElementsToolSectionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.actor.PhysicalActorToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentToolProvider;
import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentToolProvider;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.diagram.DiagramPalette;
import org.eclipse.sirius.components.view.diagram.DiagramToolSection;

/**
 * Provides the diagram palette of the PAB diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    public DiagramPalette createDiagramPalette(IViewDiagramElementFinder cache) {
        return this.diagramBuilderHelper.newDiagramPalette()
                .toolSections(this.createRelatedElementsToolSection())
                .nodeTools(new PhysicalComponentToolProvider().createNewNodeComponentTool(cache),
                        new BehaviorComponentToolProvider().createNewBehaviorComponentTool(cache),
                        new PhysicalActorToolProvider().createNewPhysicalActorTool(cache))
                .build();
    }

    private DiagramToolSection createRelatedElementsToolSection() {
        DiagramToolSection relatedElementsToolSection = new RelatedElementsToolSectionProvider().createDiagramToolSection();
        AllContainedElementsToolProvider allContainedElementsToolProvider = new AllContainedElementsToolProvider();
        relatedElementsToolSection.getNodeTools().add(allContainedElementsToolProvider.createContainedElementsTool());
        relatedElementsToolSection.getNodeTools().add(allContainedElementsToolProvider.createRecursiveContainedElementsTool());
        return relatedElementsToolSection;
    }
}
