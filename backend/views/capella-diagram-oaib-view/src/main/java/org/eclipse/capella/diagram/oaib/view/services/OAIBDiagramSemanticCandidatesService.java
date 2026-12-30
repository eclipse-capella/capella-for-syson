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

import java.util.List;

import org.eclipse.capella.model.services.operational.analysis.OAQueryService;
import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;

/**
 * Semantic candidate services of the OAIB diagram.
 *
 * @author gdaniel
 */
public class OAIBDiagramSemanticCandidatesService {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final OAQueryService oaQueryService = new OAQueryService();

    public List<ActionUsage> getOperationalActivityCandidates(Element self, List<?> ancestors) {
        final List<ActionUsage> result;
        // The context Activity can also have a node; only root evaluation has one graphical ancestor.
        if (ancestors != null && ancestors.size() == 1) {
            result = this.oaQueryService.getOperationalActivities(self);
        } else {
            result = this.commonQueryService.getDescendants(self, this.oaQueryService::isOperationalActivity).stream()
                    .map(ActionUsage.class::cast)
                    .toList();
        }
        return result;
    }

    public List<FlowUsage> getOperationalProcessSelectionDialogCandidates(Element self) {
        return this.commonQueryService.getFunctionalExchanges(self).stream()
                .filter(functionalExchange -> this.commonQueryService.isInPerspective(functionalExchange, ArcadiaEngineeringPerspective.OperationalAnalysis))
                .toList();
    }
}
