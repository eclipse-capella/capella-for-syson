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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        List<ActionUsage> result = new ArrayList<>();
        if (this.oaQueryService.isOperationalActivity(self) && !Objects.equals(self.getOwner(), this.commonQueryService.getFunctionsPackage(self).orElse(null))) {
            // The diagram target object can be represented if it isn't the root operational activity.
            result.add((ActionUsage) self);
        }
        result.addAll(this.commonQueryService.getDescendants(self, this.oaQueryService::isOperationalActivity).stream()
                .map(ActionUsage.class::cast)
                .toList());
        return result;
    }

    public ActionUsage getContainedInTargetCandidate(ActionUsage self) {
        return EMFUtils.getFirstAncestor(ActionUsage.class, self, parent -> parent != self && this.oaQueryService.isOperationalActivity(parent))
                .orElse(null);
    }
}
