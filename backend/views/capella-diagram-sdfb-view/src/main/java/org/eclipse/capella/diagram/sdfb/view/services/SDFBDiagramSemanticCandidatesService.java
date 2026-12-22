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

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;

/**
 * Semantic candidate services of the SDFB diagram.
 *
 * @author adieumegard
 */
public class SDFBDiagramSemanticCandidatesService {

    private final CommonQueryService commonQueryService;

    public SDFBDiagramSemanticCandidatesService() {
        this.commonQueryService = new CommonQueryService();
    }

    public List<FlowUsage> getFunctionalChainSelectionDialogCandidates(Element self) {
        return this.commonQueryService.getFunctionalExchanges(self).stream()
                .filter(functionalExchange -> this.commonQueryService.isInPerspective(functionalExchange, ArcadiaEngineeringPerspective.SystemAnalysis))
                .toList();
    }

}
