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

import org.eclipse.capella.model.services.system.analysis.SAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;

/**
 * Services of the SDFB diagram.
 *
 * @author vblainobeo
 */
public class SDFBDiagramService {

    private final SAQueryService saQueryService = new SAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    public boolean canCreateSDFBDiagram(Element self) {
        return this.saQueryService.isSystemFunction(self);
    }

    public List<ActionUsage> getSDFBFunctionCandidates(Element parent, List<?> ancestors) {
        List<ActionUsage> candidates;
        if (ancestors != null && ancestors.size() == 1) {
            candidates = this.commonQueryService.getFunctions(parent).stream()
                    .filter(this.saQueryService::isSystemFunction)
                    .toList();
        } else {
            candidates = this.commonQueryService.getSubFunctions(parent);
        }
        return candidates;
    }
}
