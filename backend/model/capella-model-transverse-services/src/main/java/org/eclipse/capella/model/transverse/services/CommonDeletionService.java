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
package org.eclipse.capella.model.transverse.services;

import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_COMPONENTS;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.Usage;

/**
 * Common semantic element deletion service.
 *
 * @author gdaniel
 */
public class CommonDeletionService {

    private final CommonQueryService commonQueryService;

    private final CapellaDeleteService capellaDeleteService;

    public CommonDeletionService() {
        this.commonQueryService = new CommonQueryService();
        this.capellaDeleteService = new CapellaDeleteService();
    }

    public Element delete(Element element) {
        return this.capellaDeleteService.deleteFromModel(element);
    }

    public void deleteReferenceUsage(Usage referenceUsage) {
        this.capellaDeleteService.deleteReferenceUsage(referenceUsage);
    }

    public Usage deleteCapabilityInvolvement(Usage capability, PartUsage component) {
        var involvedComponents = this.commonQueryService.getInvolvedComponents(capability);
        if (!involvedComponents.contains(component)) {
            return null;
        }
        List<Feature> remainingComponents = new ArrayList<>(involvedComponents);
        remainingComponents.remove(component);
        CommonUpdateService commonUpdateService = new CommonUpdateService();
        if (remainingComponents.isEmpty()) {
            commonUpdateService.deleteReference(capability, ARCADIA_INVOLVED_COMPONENTS);
        } else {
            commonUpdateService.setFeatureReferenceValues(capability, this.commonQueryService.getArcadiaType(capability).orElseThrow(),
                    ARCADIA_INVOLVED_COMPONENTS, remainingComponents, SysmlPackage.eINSTANCE.getPartUsage());
        }
        return capability;
    }

}
