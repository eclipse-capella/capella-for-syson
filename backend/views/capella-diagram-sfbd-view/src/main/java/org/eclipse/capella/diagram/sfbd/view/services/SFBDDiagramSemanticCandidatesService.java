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

package org.eclipse.capella.diagram.sfbd.view.services;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;

/**
 * Semantic candidate services of the SFBD diagram.
 *
 * @author gdaniel
 */
public class SFBDDiagramSemanticCandidatesService {

    private final CommonQueryService commonQueryService;

    public SFBDDiagramSemanticCandidatesService() {
        this.commonQueryService = new CommonQueryService();
    }

    public ActionUsage getContainedInTargetCandidate(ActionUsage self) {
        return EMFUtils.getFirstAncestor(ActionUsage.class, self, parent -> parent != self && this.commonQueryService.isFunction(parent))
                .orElse(null);
    }
}
