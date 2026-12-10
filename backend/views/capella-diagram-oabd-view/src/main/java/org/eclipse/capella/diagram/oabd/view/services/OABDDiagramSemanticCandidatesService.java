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

package org.eclipse.capella.diagram.oabd.view.services;

import java.util.List;

import org.eclipse.capella.model.services.operational.analysis.OAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;

/**
 * Semantic candidate services of the OABD diagram.
 *
 * @author gdaniel
 */
public class OABDDiagramSemanticCandidatesService {

    private final CommonQueryService commonQueryService;

    private final OAQueryService oaQueryService;

    public OABDDiagramSemanticCandidatesService() {
        this.commonQueryService = new CommonQueryService();
        this.oaQueryService = new OAQueryService();
    }

    public List<ActionUsage> getOperationalActivityCandidates(Element self) {
        return this.commonQueryService.getDescendants(self, this.oaQueryService::isOperationalActivity).stream()
                .map(ActionUsage.class::cast)
                .toList();
    }

    public ActionUsage getContainedInTarget(ActionUsage self) {
        return EMFUtils.getFirstAncestor(ActionUsage.class, self, parent -> parent != self && this.oaQueryService.isOperationalActivity(parent))
                .orElse(null);
    }
}
