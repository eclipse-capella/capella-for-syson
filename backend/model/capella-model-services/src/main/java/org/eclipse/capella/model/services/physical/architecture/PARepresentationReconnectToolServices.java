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
package org.eclipse.capella.model.services.physical.architecture;

import java.util.Objects;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.syson.diagram.services.DiagramMutationElementService;
import org.eclipse.syson.services.api.ISysMLMoveElementService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.PortUsage;

/**
 * Overrides transverse Component Exchange reconnection with PA endpoint and storage constraints.
 *
 * @author tbezierslafosse
 */
public class PARepresentationReconnectToolServices {

    private final ISysMLMoveElementService moveService;

    private final DiagramMutationElementService diagramMutationElementService;

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final PAQueryService paQueryService = new PAQueryService();

    public PARepresentationReconnectToolServices(ISysMLMoveElementService moveService, DiagramMutationElementService diagramMutationElementService) {
        this.moveService = Objects.requireNonNull(moveService);
        this.diagramMutationElementService = Objects.requireNonNull(diagramMutationElementService);
    }

    /**
     * Reconnects to a valid source Component Port without moving ports or removing allocations.
     */
    public Element reconnectComponentExchangeSourcePA(InterfaceUsage exchange, Element newSource, IEditingContext editingContext, Diagram diagram) {
        var target = this.commonQueryService.getComponentExchangeTarget(exchange);
        if (newSource instanceof PortUsage port && this.commonQueryService.isComponentExchange(exchange)
                && this.paQueryService.canCreateComponentExchangePA(port, target) && this.updateComponentExchangeOwner(exchange, port, target)) {
            this.diagramMutationElementService.reconnectSource(exchange, port, null, null, editingContext, diagram);
        }
        return newSource;
    }

    /**
     * Reconnects to a valid target Component Port without moving ports or removing allocations.
     */
    public Element reconnectComponentExchangeTargetPA(InterfaceUsage exchange, Element newTarget, IEditingContext editingContext, Diagram diagram) {
        var source = this.commonQueryService.getComponentExchangeSource(exchange);
        if (newTarget instanceof PortUsage port && this.commonQueryService.isComponentExchange(exchange)
                && this.paQueryService.canCreateComponentExchangePA(source, port) && this.updateComponentExchangeOwner(exchange, source, port)) {
            this.diagramMutationElementService.reconnectTarget(exchange, port, null, null, editingContext, diagram);
        }
        return newTarget;
    }

    /**
     * Reconnects a temporary Physical Link to an existing Physical Port, preserving ports and the marker.
     */
    public Element reconnectPhysicalLinkSource(InterfaceUsage link, Element newSource, IEditingContext editingContext, Diagram diagram) {
        var target = this.commonQueryService.getComponentExchangeTarget(link);
        if (newSource instanceof PortUsage port && this.paQueryService.isPhysicalLink(link)
                && this.paQueryService.canCreatePhysicalLink(port, target) && this.updateComponentExchangeOwner(link, port, target)) {
            this.diagramMutationElementService.reconnectSource(link, port, null, null, editingContext, diagram);
        }
        return newSource;
    }

    /**
     * Reconnects a temporary Physical Link target without moving ports or removing allocations.
     */
    public Element reconnectPhysicalLinkTarget(InterfaceUsage link, Element newTarget, IEditingContext editingContext, Diagram diagram) {
        var source = this.commonQueryService.getComponentExchangeSource(link);
        if (newTarget instanceof PortUsage port && this.paQueryService.isPhysicalLink(link)
                && this.paQueryService.canCreatePhysicalLink(source, port) && this.updateComponentExchangeOwner(link, source, port)) {
            this.diagramMutationElementService.reconnectTarget(link, port, null, null, editingContext, diagram);
        }
        return newTarget;
    }

    private boolean updateComponentExchangeOwner(InterfaceUsage exchange, PortUsage source, PortUsage target) {
        return this.commonQueryService.findClosestCommonAncestor(source, target,
                this.paQueryService::canContainComponentExchange)
                .filter(owner -> owner == exchange.getOwner() || this.moveService.moveSemanticElement(exchange, owner).isSuccess())
                .isPresent();
    }
}
