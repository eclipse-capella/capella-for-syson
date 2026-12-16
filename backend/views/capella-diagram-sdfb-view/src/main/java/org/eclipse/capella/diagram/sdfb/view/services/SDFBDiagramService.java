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

import java.util.List;
import java.util.Objects;

import org.eclipse.capella.model.services.system.analysis.SAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;

/**
 * Services of the SDFB diagram.
 *
 * @author vblainobeo
 */
public class SDFBDiagramService {

    private final SAQueryService saQueryService;

    private final CommonQueryService commonQueryService;

    private final IIdentityService identityService;

    public SDFBDiagramService(IIdentityService identityService) {
        this.identityService = Objects.requireNonNull(identityService);
        this.saQueryService = new SAQueryService();
        this.commonQueryService = new CommonQueryService();
    }

    public boolean canCreateSDFBDiagram(Element self) {
        return this.saQueryService.isSystemFunction(self);
    }

    public List<ActionUsage> getSDFBFunctionCandidates(Element parent, DiagramContext diagramContext) {
        List<ActionUsage> candidates;
        if (diagramContext != null && Objects.equals(this.identityService.getId(parent), diagramContext.diagram().getTargetObjectId())) {
            candidates = this.commonQueryService.getFunctions(parent).stream()
                    .filter(this.saQueryService::isSystemFunction)
                    .toList();
        } else {
            candidates = this.commonQueryService.getSubFunctions(parent);
        }
        return candidates;
    }
}
