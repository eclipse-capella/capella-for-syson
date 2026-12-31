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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.eclipse.capella.common.view.diagram.services.api.IShowContainedElementsService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IRepresentationDescriptionSearchService;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.ViewCreationRequest;
import org.eclipse.sirius.components.diagrams.ViewDeletionRequest;
import org.eclipse.sirius.components.diagrams.description.DiagramDescription;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;
import org.eclipse.syson.util.NodeFinder;
import org.springframework.stereotype.Service;

/**
 * Services to show the contained elements in the provided context.
 *
 * @author gdaniel
 */
@Service
public class ShowContainedElementsService implements IShowContainedElementsService {

    private final DiagramMutationElementService diagramMutationElementService;

    private final IRepresentationDescriptionSearchService representationDescriptionSearchService;

    private final IIdentityService identityService;

    public ShowContainedElementsService(DiagramMutationElementService diagramMutationElementService, IRepresentationDescriptionSearchService representationDescriptionSearchService,
            IIdentityService identityService) {
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.representationDescriptionSearchService = Objects.requireNonNull(representationDescriptionSearchService);
        this.identityService = Objects.requireNonNull(identityService);
    }

    /**
     * Displays elements contained in the diagram's target object.
     * <p>
     * This method is <i>not</i> recursive: it only displays the direct children of the diagram's target object ({@code self}), and place them on the diagram itself. This method only works on diagrams
     * for now (i.e. {@code selectedNode == null}): calling it on an existing node won't display anything.
     *
     * @param self
     *         the element containing elements to display
     * @param editingContext
     *         the editing context
     * @param diagramContext
     *         the diagram context
     * @param convertedNodes
     *         the mapping from view node descriptions to converted diagram node descriptions
     * @return {@code self}
     */
    public Element showAllContainedElements(Element self, IEditingContext editingContext, DiagramContext diagramContext, Node selectedNode,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        Object normalizedGraphicalParent = selectedNode;
        if (selectedNode == null) {
            normalizedGraphicalParent = diagramContext.diagram();
        }
        List<Element> containedElements = this.getContainedElements(self, normalizedGraphicalParent, editingContext, diagramContext, convertedNodes);
        for (Element containedElement : containedElements) {
            this.diagramMutationElementService.createView(containedElement, editingContext, diagramContext, normalizedGraphicalParent, convertedNodes);
        }
        return self;
    }

    public Element showAllContainedElementsRecursive(Element self, IEditingContext editingContext, DiagramContext diagramContext, Object graphicalParent,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        Object normalizedGraphicalParent = graphicalParent;
        if (normalizedGraphicalParent == null) {
            // Ensure the graphicalParent cannot be null: this simplifies parent comparison in the recursive calls.
            normalizedGraphicalParent = diagramContext.diagram();
        }
        this.showAllContainedElementsRecursive(self, editingContext, diagramContext, normalizedGraphicalParent, convertedNodes, new HashSet<>());
        return self;
    }

    private void showAllContainedElementsRecursive(Element self, IEditingContext editingContext, DiagramContext diagramContext, Object graphicalParent,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes, Set<Element> displayedElements) {
        if (displayedElements.add(self)) {
            // Stop the recursion if we already displayed self.
            this.getContainedElements(self, graphicalParent, editingContext, diagramContext, convertedNodes).stream()
                    .filter(containedElement -> !displayedElements.contains(containedElement))
                    .forEach(containedElement -> {
                        Optional<Node> optionalNode = new NodeFinder(diagramContext.diagram()).getOneNodeMatching(
                                node -> Objects.equals(node.getTargetObjectId(), this.identityService.getId(containedElement)));
                        if (optionalNode.isPresent()) {
                            Node existingNode = optionalNode.get();
                            if (new NodeFinder(diagramContext.diagram()).getParent(existingNode) != graphicalParent) {
                                // A node already exists for the element, but it isn't correctly placed: create a view at the appropriate location, then delete the misplaced view.
                                ViewCreationRequest viewCreationRequest = this.diagramMutationElementService.createView(containedElement, editingContext, diagramContext, graphicalParent,
                                        convertedNodes);
                                if (viewCreationRequest != null) {
                                    // Delete the existing view only if we managed to create a new one.
                                    diagramContext.viewDeletionRequests().add(ViewDeletionRequest.newViewDeletionRequest().elementId(existingNode.getId()).build());
                                    this.showAllContainedElementsRecursive(containedElement, editingContext, diagramContext, viewCreationRequest, convertedNodes, displayedElements);
                                }
                            } else {
                                // A node already exists for the element, and it is correctly placed: continue the recursion from it instead of creating a new view.
                                this.showAllContainedElementsRecursive(containedElement, editingContext, diagramContext, optionalNode.get(), convertedNodes, displayedElements);
                            }
                        } else {
                            ViewCreationRequest viewCreationRequest = this.diagramMutationElementService.createView(containedElement, editingContext, diagramContext, graphicalParent, convertedNodes);
                            if (viewCreationRequest != null) {
                                this.showAllContainedElementsRecursive(containedElement, editingContext, diagramContext, viewCreationRequest, convertedNodes, displayedElements);
                            }
                        }
                    });
        }
    }

    private List<Element> getContainedElements(Element self, Object graphicalParent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        List<Element> result = new ArrayList<>();

        VariableManager variableManager = new VariableManager();
        variableManager.put(RepresentationVariables.SELF.name(), self);
        variableManager.put(CoreVariables.EDITING_CONTEXT.name(), editingContext);
        variableManager.put(DiagramContext.DIAGRAM_CONTEXT, diagramContext);
        // Current candidates only need to distinguish diagram-level evaluation from evaluation inside a node.
        variableManager.put(NodeDescription.ANCESTORS, List.of());

        if (graphicalParent instanceof Diagram) {
            variableManager.put(NodeDescription.ANCESTORS, List.of(self));
            // There is no graphical parent: we are looking for the contained element on the diagram.
            // We retrieve them by iterating the semantic candidates of the top-level node descriptions.
            Optional<DiagramDescription> optionalDiagramDescription = this.representationDescriptionSearchService.findById(editingContext, diagramContext.diagram().getDescriptionId())
                    .filter(DiagramDescription.class::isInstance)
                    .map(DiagramDescription.class::cast);
            if (optionalDiagramDescription.isPresent()) {
                DiagramDescription diagramDescription = optionalDiagramDescription.get();
                for (NodeDescription nodeDescription : diagramDescription.getNodeDescriptions()) {
                    List<Element> elements = nodeDescription.getSemanticElementsProvider().apply(variableManager.createChild())
                            .stream()
                            .filter(Element.class::isInstance)
                            .map(Element.class::cast)
                            // Only include direct semantic children when looking for elements on the diagram.
                            // This implies that Requirements aren't considered by this method, since they are always defined in their own package.
                            .filter(element -> self.getOwnedElement().contains(element))
                            .toList();
                    result.addAll(elements);
                }
            }
        } else {
            Optional<NodeDescription> optionalNodeDescription = convertedNodes.values().stream()
                    .filter(nodeDescription -> Objects.equals(nodeDescription.getId(), this.getNodeDescriptionId(graphicalParent)))
                    .findFirst();
            if (optionalNodeDescription.isPresent()) {
                NodeDescription nodeDescription = optionalNodeDescription.get();
                List<NodeDescription> childNodeDescriptions = this.getAllChildNodeDescriptions(nodeDescription, convertedNodes);
                List<Element> allCandidates = new ArrayList<>();
                for (NodeDescription childNodeDescription : childNodeDescriptions) {
                    List<Element> elements = childNodeDescription.getSemanticElementsProvider().apply(variableManager.createChild())
                            .stream()
                            .filter(Element.class::isInstance)
                            .map(Element.class::cast)
                            // Exclude self, it can never be a child of itself and causes issues which loose semantic candidate expressions.
                            .filter(element -> element != self)
                            .toList();
                    allCandidates.addAll(elements);
                }
                for (Element candidate : allCandidates) {
                    // Display all the elements that match a semantic candidate of the selectedNode's child descriptions, but aren't a semantic descendant
                    // of any other retrieved elements. This avoids flattening hierarchies of operational activities, or allocated functions.
                    boolean shouldDisplay = allCandidates.stream()
                            .noneMatch(otherCandidate -> otherCandidate != candidate && EMFUtils.isAncestor(otherCandidate, candidate));
                    if (shouldDisplay) {
                        result.add(candidate);
                    }
                }
            }
        }
        return result;
    }

    private String getNodeDescriptionId(Object graphicalElement) {
        String result = null;
        if (graphicalElement instanceof Node node) {
            result = node.getDescriptionId();
        } else if (graphicalElement instanceof ViewCreationRequest viewCreationRequest) {
            result = viewCreationRequest.getDescriptionId();
        }
        return result;
    }

    private List<NodeDescription> getAllChildNodeDescriptions(NodeDescription nodeDescription, Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        List<NodeDescription> result = new ArrayList<>();
        result.addAll(nodeDescription.getChildNodeDescriptions());
        result.addAll(convertedNodes.values().stream()
                .filter(convertedNode -> nodeDescription.getReusedChildNodeDescriptionIds().contains(convertedNode.getId()))
                .toList());
        return result;
    }
}
