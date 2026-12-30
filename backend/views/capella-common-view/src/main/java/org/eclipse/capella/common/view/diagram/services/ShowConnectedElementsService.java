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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewService;
import org.eclipse.capella.common.view.diagram.services.api.IShowConnectedElementsService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.EdgeDescription;
import org.eclipse.sirius.components.view.emf.IViewRepresentationDescriptionSearchService;
import org.eclipse.sirius.components.view.emf.api.IViewAQLInterpreterFactory;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.sysml.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Services to show the connected elements in the provided context.
 *
 * @author gdaniel
 */
@Service
public class ShowConnectedElementsService implements IShowConnectedElementsService {

    private final Logger logger = LoggerFactory.getLogger(ShowConnectedElementsService.class);

    private final IViewRepresentationDescriptionSearchService viewRepresentationDescriptionSearchService;

    private final IViewAQLInterpreterFactory interpreterFactory;

    private final DiagramMutationElementService diagramMutationElementService;

    private final IDiagramViewService diagramViewService;

    private final IIdentityService identityService;

    private final CommonQueryService commonQueryService;

    public ShowConnectedElementsService(IViewRepresentationDescriptionSearchService viewRepresentationDescriptionSearchService, IViewAQLInterpreterFactory interpreterFactory,
            DiagramMutationElementService diagramMutationElementService, IDiagramViewService diagramViewService, IIdentityService identityService) {
        this.viewRepresentationDescriptionSearchService = Objects.requireNonNull(viewRepresentationDescriptionSearchService);
        this.interpreterFactory = Objects.requireNonNull(interpreterFactory);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.diagramViewService = Objects.requireNonNull(diagramViewService);
        this.identityService = Objects.requireNonNull(identityService);
        this.commonQueryService = new CommonQueryService();
    }

    public Element showAllConnectedElements(Element self, IEditingContext editingContext, DiagramContext diagramContext, Node selectedNode,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        if (selectedNode != null) {
            // We can't show the connected elements of the diagram itself.
            List<Element> connectedElements = this.getConnectedElements(self, selectedNode, editingContext, diagramContext, convertedNodes);
            for (Element connectedElement : connectedElements) {
                this.diagramViewService.resolveParentView(connectedElement, editingContext, diagramContext, convertedNodes).ifPresent(parentView -> {
                    // For now we do not support moving existing nodes in the created view.
                    this.diagramMutationElementService.createView(connectedElement, editingContext, diagramContext, parentView, convertedNodes);
                });
            }
        } else {
            // The tool should never be called in the diagram itself.
            this.logger.atWarn()
                    .setMessage("Cannot show connected elements of selected node")
                    .addKeyValue("selectedNode", selectedNode)
                    .log();
        }
        return self;
    }

    private List<Element> getConnectedElements(Element self, Node selectedNode, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes) {
        List<Element> result = new ArrayList<>();

        List<String> borderNodeTargetObjectIds = selectedNode.getBorderNodes().stream()
                .map(Node::getTargetObjectId)
                .toList();

        VariableManager variableManager = new VariableManager();
        variableManager.put(RepresentationVariables.SELF.name(), self);
        variableManager.put(CoreVariables.EDITING_CONTEXT.name(), editingContext);
        variableManager.put(DiagramContext.DIAGRAM_CONTEXT, diagramContext);

        Optional<DiagramDescription> optionalDiagramDescription = this.viewRepresentationDescriptionSearchService.findById(editingContext, diagramContext.diagram().getDescriptionId())
                .filter(DiagramDescription.class::isInstance)
                .map(DiagramDescription.class::cast);

        if (optionalDiagramDescription.isPresent()) {
            DiagramDescription diagramDescription = optionalDiagramDescription.get();
            AQLInterpreter interpreter = this.interpreterFactory.createInterpreter(editingContext, (View) diagramDescription.eContainer());

            for (EdgeDescription edgeDescription : diagramDescription.getEdgeDescriptions()) {
                List<Element> edgeSemanticCandidates = this.evaluateAsElements(interpreter, variableManager, edgeDescription.getSemanticCandidatesExpression());
                for (Element edgeSemanticCandidate : edgeSemanticCandidates) {
                    VariableManager edgeVariableManager = variableManager.createChild();
                    edgeVariableManager.put(RepresentationVariables.SELF.name(), edgeSemanticCandidate);
                    List<Element> edgeSources = this.evaluateAsElements(interpreter, edgeVariableManager, edgeDescription.getSourceExpression());
                    List<Element> edgeTargets = this.evaluateAsElements(interpreter, edgeVariableManager, edgeDescription.getTargetExpression());
                    if (edgeSources.stream().anyMatch(edgeSource -> Objects.equals(edgeSource, self)
                            || borderNodeTargetObjectIds.contains(this.identityService.getId(edgeSource)))) {
                        result.addAll(edgeTargets);
                    }
                    if (edgeTargets.stream().anyMatch(edgeTarget -> Objects.equals(edgeTarget, self)
                            || borderNodeTargetObjectIds.contains(this.identityService.getId(edgeTarget)))) {
                        result.addAll(edgeSources);
                    }
                }
            }
        }
        return result.stream()
                .map(element -> {
                    // It is quite hard an inefficient to try to deduce the parent of a border node that doesn't exist yet.
                    // For those (which are always representing ports), we skip the view-based resolution and look in the model for their owner.
                    if (this.commonQueryService.isFunctionPort(element) || this.commonQueryService.isComponentPort(element)) {
                        return element.getOwner();
                    } else {
                        return element;
                    }
                })
                .filter(element -> element != self)
                .distinct()
                .toList();
    }

    private List<Element> evaluateAsElements(AQLInterpreter interpreter, VariableManager variableManager, String aqlExpression) {
        return interpreter.evaluateExpression(variableManager.getVariables(), aqlExpression)
                .asObjects()
                .orElse(List.of())
                .stream()
                .filter(Element.class::isInstance)
                .map(Element.class::cast)
                .toList();
    }

}
