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
package org.eclipse.capella.model.transverse.services;

import java.util.Objects;

import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Comment;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.SatisfyRequirementUsage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;

/**
 * Java services dedicated to the reconnection tools.
 *
 * @author fbarbin
 */
public class TransverseRepresentationReconnectToolServices {

    private final ISysMLMoveElementService moveService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final CommonQueryService commonQueryService;

    private final CommonCreationService commonCreationService;

    private final IObjectSearchService objectSearchService;

    public TransverseRepresentationReconnectToolServices(ISysMLMoveElementService moveService, DiagramMutationElementService diagramMutationElementService, IObjectSearchService iObjectSearchService) {
        this.moveService = Objects.requireNonNull(moveService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
        this.objectSearchService = Objects.requireNonNull(iObjectSearchService);
        this.commonQueryService = new CommonQueryService();
        this.commonCreationService = new CommonCreationService();
    }

    /**
     * Reconnects the source to another OUT function port without moving the previous port.
     */
    public Feature reconnectFunctionalExchangeSource(FlowUsage functionalExchange, Feature newSource, Feature oldSource, Node sourceNode, Node targetNode, IEditingContext editingContext,
            Diagram diagram) {
        var function = newSource.getOwner();
        if (this.isValidFunctionalExchangePort(functionalExchange, newSource, FeatureDirectionKind.OUT) && this.commonQueryService.isFunction(function)) {
            this.diagramMutationElementService.reconnectSource(functionalExchange, newSource, sourceNode, targetNode, editingContext, diagram);
            this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange)
                    .stream()
                    .filter(chain -> !this.commonQueryService.getInvolvedFunctions(chain).contains(function))
                    .forEach(chain -> this.commonCreationService.createFunctionalChainInvolvementFunction(chain, (ActionUsage) function));
        }
        return newSource;
    }

    /**
     * Reconnects the target to another IN function port without moving the previous port.
     */
    public Feature reconnectFunctionalExchangeTarget(FlowUsage functionalExchange, Feature newTarget, Feature oldTarget, Node sourceNode, Node targetNode, IEditingContext editingContext,
            Diagram diagram) {
        var function = newTarget.getOwner();
        if (this.isValidFunctionalExchangePort(functionalExchange, newTarget, FeatureDirectionKind.IN) && this.commonQueryService.isFunction(function)) {
            this.diagramMutationElementService.reconnectTarget(functionalExchange, newTarget, sourceNode, targetNode, editingContext, diagram);
            this.commonQueryService.getFunctionalChainsImpliedIn(functionalExchange)
                    .stream()
                    .filter(chain -> !this.commonQueryService.getInvolvedFunctions(chain).contains(function))
                    .forEach(chain -> this.commonCreationService.createFunctionalChainInvolvementFunction(chain, (ActionUsage) function));
        }
        return newTarget;
    }

    private boolean isValidFunctionalExchangePort(FlowUsage functionalExchange, Feature newPort, FeatureDirectionKind expectedDirection) {
        boolean valid = false;
        if (this.commonQueryService.isFunctionPort(newPort)) {
            if (expectedDirection == FeatureDirectionKind.OUT && this.commonQueryService.getFunctionalExchangeTarget(functionalExchange) instanceof Feature target) {
                valid = this.commonQueryService.canCreateFunctionalExchange(newPort, target);
            } else if (expectedDirection == FeatureDirectionKind.IN && this.commonQueryService.getFunctionalExchangeSource(functionalExchange) instanceof Feature source) {
                valid = this.commonQueryService.canCreateFunctionalExchange(source, newPort);
            }
        }
        return valid;
    }

    /**
     * Reconnects the source to a component port unless its direction is IN.
     * <p>
     * Reconnecting to a component moves the existing semantic port, as required by Communication Means.
     * </p>
     *
     * @param componentExchange
     *         the exchange to reconnect
     * @param newSource
     *         the new source port or component
     * @param editingContext
     *         the editing context
     * @param diagram
     *         the diagram
     * @return the selected source
     */
    public Element reconnectComponentExchangeSource(InterfaceUsage componentExchange, Element newSource, IEditingContext editingContext, Diagram diagram) {
        var sourcePort = this.commonQueryService.getComponentExchangeSource(componentExchange);
        var targetPort = this.commonQueryService.getComponentExchangeTarget(componentExchange);
        if (this.commonQueryService.isComponent(newSource) && sourcePort != null && targetPort != null && !Objects.equals(newSource, targetPort.getOwner())) {
            // We are reconnecting to a component (e.g. in the OA perspective), not a port.
            var previousOwner = sourcePort.getOwner();
            if (this.moveService.moveSemanticElement(sourcePort, newSource).isSuccess()) {
                if (this.updateComponentExchangeOwner(componentExchange, sourcePort, targetPort)) {
                    this.diagramMutationElementService.reconnectSource(componentExchange, sourcePort, null, null, editingContext, diagram);
                } else {
                    // We can't find an owner for the exchange, we cancel the reconnect and move the port back to its original owner.
                    this.moveService.moveSemanticElement(sourcePort, previousOwner);
                }
            }
        } else if (this.commonQueryService.isComponentPort(newSource)
                && this.commonQueryService.canCreateComponentExchange((PortUsage) newSource, targetPort)
                && this.updateComponentExchangeOwner(componentExchange, (PortUsage) newSource, targetPort)) {
            this.diagramMutationElementService.reconnectSource(componentExchange, (PortUsage) newSource, null, null, editingContext, diagram);
        }
        return newSource;
    }

    /**
     * Reconnects the target to a component port unless its direction is OUT.
     * <p>
     * Reconnecting to a component moves the existing semantic port, as required by Communication Means.
     * </p>
     *
     * @param componentExchange
     *         the exchange to reconnect
     * @param newTarget
     *         the new target port or component
     * @param editingContext
     *         the editing context
     * @param diagram
     *         the diagram
     * @return the selected target
     */
    public Element reconnectComponentExchangeTarget(InterfaceUsage componentExchange, Element newTarget, IEditingContext editingContext, Diagram diagram) {
        var sourcePort = this.commonQueryService.getComponentExchangeSource(componentExchange);
        var targetPort = this.commonQueryService.getComponentExchangeTarget(componentExchange);
        if (this.commonQueryService.isComponent(newTarget) && sourcePort != null && targetPort != null && !Objects.equals(newTarget, sourcePort.getOwner())) {
            // We are reconnecting to a component (e.g. in the OA perspective), not a port.
            var previousOwner = targetPort.getOwner();
            if (this.moveService.moveSemanticElement(targetPort, newTarget).isSuccess()) {
                if (this.updateComponentExchangeOwner(componentExchange, sourcePort, targetPort)) {
                    // Use null sourceNode and targetNode to prevent SysON from computing the new owner of the exchange:
                    // SysON's owner computation relies on graphical nodes and is not aligned with Capella.
                    this.diagramMutationElementService.reconnectTarget(componentExchange, targetPort, null, null, editingContext, diagram);
                } else {
                    // We can't find an owner for the exchange, we cancel the reconnect and move the port back to its original owner.
                    this.moveService.moveSemanticElement(targetPort, previousOwner);
                }
            }
        } else if (this.commonQueryService.isComponentPort(newTarget)
                && this.commonQueryService.canCreateComponentExchange(sourcePort, (PortUsage) newTarget)
                && this.updateComponentExchangeOwner(componentExchange, sourcePort, (PortUsage) newTarget)) {
            this.diagramMutationElementService.reconnectTarget(componentExchange, (PortUsage) newTarget, null, null, editingContext, diagram);
        }
        return newTarget;
    }

    private boolean updateComponentExchangeOwner(InterfaceUsage componentExchange, PortUsage sourcePort, PortUsage targetPort) {
        // Updates the owner of the component exchange based on its source/target.
        // We do it at the semantic level since we want to bypass SysON implementation, which relies on graphical nodes.
        var currentOwner = componentExchange.getOwner();
        boolean result = EcoreUtil.isAncestor(currentOwner, sourcePort) && EcoreUtil.isAncestor(currentOwner, targetPort);
        if (!result) {
            var owner = this.commonQueryService.findClosestCommonAncestor(sourcePort, targetPort,
                    element -> this.commonQueryService.isComponent(element) || this.commonQueryService.isStructurePackage(element));
            result = owner.isPresent() && this.moveService.moveSemanticElement(componentExchange, owner.get()).isSuccess();
        }
        return result;
    }

    public Element reconnectAnnotating(Element newTarget, Element oldTarget) {
        if (newTarget instanceof Comment || oldTarget instanceof Comment) {
            this.moveService.moveSemanticElement(oldTarget, newTarget);
        }
        return newTarget;
    }

    public Element reconnectDescribes(SatisfyRequirementUsage edgeSemanticElement, Element newReconnectionTarget, boolean isSource) {
        if (isSource) {
            if (this.commonQueryService.canCreateDescribes(newReconnectionTarget, edgeSemanticElement.getOwner())) {
                // The graphical source is the Requirement, which is the target of the SysML satisfaction.
                this.diagramMutationElementService.reconnectSatisfyRequirementTarget(edgeSemanticElement, newReconnectionTarget);
            }
        } else if (this.commonQueryService.canCreateDescribes(edgeSemanticElement.getSatisfiedRequirement(), newReconnectionTarget)) {
            this.moveService.moveSemanticElement(edgeSemanticElement, newReconnectionTarget);
        }
        return newReconnectionTarget;
    }

    public ActionUsage reconnectContainedIn(ActionUsage edgeSemanticElement, ActionUsage newReconnectionTarget, Diagram diagram, IEditingContext editingContext) {
        // Get the first parent function: it may not be the owner if the element is contained in a package not visible on the diagram.
        var previousParent = EMFUtils.getFirstAncestor(ActionUsage.class, edgeSemanticElement, parent -> parent != edgeSemanticElement && this.commonQueryService.isFunction(parent))
                .orElse(null);
        if (previousParent != newReconnectionTarget) {
            var diagramRoot = this.objectSearchService.getObject(editingContext, diagram.getTargetObjectId())
                    .filter(ActionUsage.class::isInstance)
                    .map(ActionUsage.class::cast)
                    .orElse(null);

            this.moveService.moveSemanticElement(newReconnectionTarget, previousParent);
            this.moveService.moveSemanticElement(edgeSemanticElement, diagramRoot);
        }
        return newReconnectionTarget;
    }

    public ActionUsage reconnectContainedInTarget(ActionUsage edgeSemanticElement, ActionUsage newReconnectionTarget) {
        if (edgeSemanticElement != newReconnectionTarget) {
            this.moveService.moveSemanticElement(edgeSemanticElement, newReconnectionTarget);
        }
        return newReconnectionTarget;
    }
}
