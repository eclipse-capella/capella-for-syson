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

package org.eclipse.capella.diagram.sdfb.view.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;

/**
 * Creation services of the SDFB diagram.
 *
 * @author adieumegard
 */
public class SDFBDiagramCreationService {

    private final CommonQueryService commonQueryService;

    private final CommonCreationService commonCreationService;

    private final IObjectSearchService objectSearchService;

    public SDFBDiagramCreationService(IObjectSearchService objectSearchService) {
        this.commonQueryService = new CommonQueryService();
        this.commonCreationService = new CommonCreationService();
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
    }

    public boolean canCreateFunctionalChainOnMultiSelection(List<?> self) {
        return self.stream()
                .allMatch(object -> object instanceof Element element && this.commonQueryService.isFunctionalExchange(element));
    }

    public boolean canCreateFunctionalChainOnEdgeSelection(Element self) {
        return this.canCreateFunctionalChainOnMultiSelection(List.of(self));
    }

    public ActionUsage createFunctionalChainOnMultiSelection(List<?> self, IEditingContext editingContext, DiagramContext diagramContext) {
        ActionUsage result = null;
        if (this.canCreateFunctionalChainOnMultiSelection(self)) {
            // All the selected elements are functional exchanges
            Optional<Object> optionalDiagramElement = this.objectSearchService.getObject(editingContext, diagramContext.diagram().getTargetObjectId());
            if (optionalDiagramElement.isPresent() && optionalDiagramElement.get() instanceof Element diagramElement) {
                result = this.commonCreationService.createFunctionalChain(diagramElement, new ArrayList<>(self));
            }
        }
        return result;
    }

    public ActionUsage createFunctionalChainOnEdgeSelection(Element self, IEditingContext editingContext, DiagramContext diagramContext) {
        return this.createFunctionalChainOnMultiSelection(List.of(self), editingContext, diagramContext);
    }

}
