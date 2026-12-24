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
import org.eclipse.capella.diagram.pab.view.services.PABRepresentationDropService;
import org.eclipse.capella.diagram.pab.view.nodes.requirement.RequirementToolProvider;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.DiagramPalette;
import org.eclipse.sirius.components.view.diagram.DiagramToolSection;
import org.eclipse.sirius.components.view.diagram.DropTool;
import org.eclipse.sirius.components.view.emf.diagram.ViewDiagramDescriptionConverter;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides the diagram palette of the PAB diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramPaletteProvider {

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    private final ViewBuilders viewBuilderHelper = new ViewBuilders();

    public DiagramPalette createDiagramPalette(IViewDiagramElementFinder cache) {
        return this.diagramBuilderHelper.newDiagramPalette()
                .toolSections(this.createRelatedElementsToolSection())
                .dropTool(this.createDropFromExplorerTool())
                .dropNodeTool(new PABDropToolProvider().createDiagramDropTool(cache))
                .nodeTools(new PhysicalComponentToolProvider().createNewNodeComponentTool(cache),
                        new BehaviorComponentToolProvider().createNewBehaviorComponentTool(cache),
                        new PhysicalActorToolProvider().createNewPhysicalActorTool(cache),
                        new RequirementToolProvider().createNewRequirementNodeTool(cache))
                .build();
    }

    public DropTool createDropFromExplorerTool() {
        var dropElementFromExplorer = this.viewBuilderHelper.newChangeContext()
                .expression(ServiceMethod.of4(PABRepresentationDropService::dropIntoDiagramFromExplorer).aqlSelf(Node.SELECTED_NODE, IEditingContext.EDITING_CONTEXT,
                        DiagramContext.DIAGRAM_CONTEXT, ViewDiagramDescriptionConverter.CONVERTED_NODES_VARIABLE));
        return this.diagramBuilderHelper.newDropTool()
                .name("Drop from Explorer")
                .body(dropElementFromExplorer.build())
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
