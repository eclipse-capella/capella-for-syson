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
package org.eclipse.capella.common.view.diagram.services;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.ViewDeletionRequest;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.eclipse.syson.util.NodeFinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Services related to Explorer drop tools in the OA perspective.
 *
 * @technical-debt This service should be removed as part of #552
 *
 * @author fbarbin
 */
public class OARepresentationDropServices {

    private static final Logger LOGGER = LoggerFactory.getLogger(OARepresentationDropServices.class);

    private final DiagramRepresentationDropService diagramRepresentationDropService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final CommonQueryService commonQueryService;

    private final IIdentityService identityService;

    private final IDiagramViewService diagramViewService;

    public OARepresentationDropServices(IIdentityService identityService, DiagramMutationElementService diagramMutationElementService,
            DiagramRepresentationDropService diagramRepresentationDropService, IDiagramViewService diagramViewService) {
        this.diagramRepresentationDropService = Objects.requireNonNull(diagramRepresentationDropService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.commonQueryService = new CommonQueryService();
        this.identityService = Objects.requireNonNull(identityService);
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
    }

    public Element dropIntoDiagramFromExplorer(Element droppedElement, Node selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (this.commonQueryService.isFunction(droppedElement)) {
            this.diagramRepresentationDropService.dropFunctionFromExplorer(droppedElement, selectedNode, editingContext, diagramContext, convertedNodes);
        } else if (droppedElement instanceof RequirementUsage requirement && !this.commonQueryService.isInPerspective(requirement, ArcadiaEngineeringPerspective.OperationalAnalysis)) {
            LOGGER.atWarn().log("Ignoring drop of requirement {} outside Operational Analysis perspective", requirement.getElementId());
        } else if (selectedNode == null) {
            this.diagramViewService.resolveParentView(droppedElement, editingContext, diagramContext, convertedNodes)
                    .ifPresent(parent -> this.diagramViewService.createView(droppedElement, parent, editingContext, diagramContext, convertedNodes));
        } else {
            var parentView = this.getDisplayedParentView(droppedElement, diagramContext).orElse(selectedNode);
            ViewCreationRequest droppedView = this.diagramMutationElementService.createView(droppedElement, editingContext, diagramContext, parentView, convertedNodes);
            if (droppedElement instanceof PartUsage component && droppedView != null) {
                this.moveDisplayedChildrenUnderParent(component, droppedView, editingContext, diagramContext, convertedNodes);
            }
        }
        return droppedElement;
    }

    private Optional<Node> getDisplayedParentView(Element droppedElement, DiagramContext diagramContext) {
        return this.commonQueryService.getParentComponent(droppedElement)
                .flatMap(parentComponent -> new NodeFinder(diagramContext.diagram())
                        .getOneNodeMatching(node -> this.identityService.getId(parentComponent).equals(node.getTargetObjectId())));
    }

    private void moveDisplayedChildrenUnderParent(PartUsage parentComponent, ViewCreationRequest parentView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        var nodeFinder = new NodeFinder(diagramContext.diagram());
        for (PartUsage childComponent : this.commonQueryService.getSubComponents(parentComponent)) {
            nodeFinder.getOneNodeMatching(node -> this.identityService.getId(childComponent).equals(node.getTargetObjectId()))
                    .filter(node -> !(nodeFinder.getParent(node) instanceof Node))
                    .ifPresent(node -> {
                        this.diagramMutationElementService.createView(childComponent, editingContext, diagramContext, parentView, convertedNodes);
                        diagramContext.viewDeletionRequests().add(ViewDeletionRequest.newViewDeletionRequest().elementId(node.getId()).build());
                    });
        }
    }
}
