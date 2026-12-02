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
package org.eclipse.capella.diagram.oaib.view.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;

/**
 * Creation services of the OAIB diagram.
 *
 * @author gdaniel
 */
public class OAIBDiagramCreationService {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final OAMutationService oaMutationService = new OAMutationService();

    private final IObjectSearchService objectSearchService;

    public OAIBDiagramCreationService(IObjectSearchService objectSearchService) {
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
    }

    public boolean canCreateOperationalProcessOnMultiSelection(List<?> self) {
        return self.stream()
                .allMatch(object -> object instanceof Element element && this.commonQueryService.isFunctionalExchange(element));
    }

    public boolean canCreateOperationalProcessOnEdgeSelection(Element self) {
        return this.canCreateOperationalProcessOnMultiSelection(List.of(self));
    }

    public ActionUsage createOperationalProcessOnMultiSelection(List<?> self, IEditingContext editingContext, DiagramContext diagramContext) {
        ActionUsage result = null;
        if (this.canCreateOperationalProcessOnMultiSelection(self)) {
            Optional<Object> optionalDiagramElement = this.objectSearchService.getObject(editingContext, diagramContext.diagram().getTargetObjectId());
            if (optionalDiagramElement.isPresent() && optionalDiagramElement.get() instanceof Element diagramElement) {
                result = this.oaMutationService.createOperationalProcessOA(diagramElement, new ArrayList<>(self));
            }
        }
        return result;
    }

    public ActionUsage createOperationalProcessOnEdgeSelection(Element self, IEditingContext editingContext, DiagramContext diagramContext) {
        return this.createOperationalProcessOnMultiSelection(List.of(self), editingContext, diagramContext);
    }
}
