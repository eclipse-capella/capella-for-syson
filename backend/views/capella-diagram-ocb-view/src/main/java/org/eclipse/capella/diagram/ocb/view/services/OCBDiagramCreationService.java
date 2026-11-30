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
package org.eclipse.capella.diagram.ocb.view.services;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.syson.sysml.Element;

/**
 * Evaluates OCB creation tool availability for semantic endpoints.
 *
 * @author tbezierslafosse
 */
public class OCBDiagramCreationService {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    /**
     * Checks that Involvement starts from a Capability and targets an Entity or Actor when an endpoint is selected.
     * An explicit {@code null} target denotes source-side availability in the node palette.
     *
     * @param source the semantic source
     * @param target the selected semantic target, or {@code null} in the node palette
     * @return whether the tool is available in the current palette context
     */
    public boolean canCreateInvolvement(Element source, Element target) {
        if (!this.commonQueryService.isCapability(source)) {
            return false;
        }
        return this.commonQueryService.canCreateCapabilityInvolvement(source, target);
    }
}
