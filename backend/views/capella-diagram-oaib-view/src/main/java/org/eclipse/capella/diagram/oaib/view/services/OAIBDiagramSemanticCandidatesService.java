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
import java.util.Objects;

import org.eclipse.capella.model.services.operational.analysis.OAQueryService;
import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;

/**
 * Semantic candidate services of the OAIB diagram.
 *
 * @author gdaniel
 */
public class OAIBDiagramSemanticCandidatesService {

    private final IIdentityService identityService;

    private final CommonQueryService commonQueryService;

    private final OAQueryService oaQueryService;

    public OAIBDiagramSemanticCandidatesService(IIdentityService identityService) {
        this.identityService = Objects.requireNonNull(identityService);
        this.commonQueryService = new CommonQueryService();
        this.oaQueryService = new OAQueryService();
    }

    public List<ActionUsage> getOperationalActivityCandidates(Element self, DiagramContext diagramContext) {
        final List<ActionUsage> result;
        String selfId = this.identityService.getId(self);
        if (Objects.equals(selfId, diagramContext.diagram().getTargetObjectId())) {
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
