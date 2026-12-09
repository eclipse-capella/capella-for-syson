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
package org.eclipse.capella.model.services.physical.architecture;

import java.util.Optional;

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;

/**
 * Physical Architecture (PA) related query service. It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author tbezierslafosse
 */
public class PAQueryService {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    /**
     * Returns the Structure package directly owned by the physical architecture containing the context.
     *
     * @param context
     *         the physical architecture package or one of its descendants
     * @return the Structure package if found
     */
    public Optional<Package> getPhysicalStructurePackage(Element context) {
        return Optional.ofNullable(context)
                .filter(element -> this.commonQueryService.isInPerspective(element, ArcadiaEngineeringPerspective.PhysicalArchitecture))
                .flatMap(this.commonQueryService::getStructurePackage);
    }

    public boolean isNodePhysicalComponent(EObject eObject) {
        if (eObject instanceof PartUsage part) {
            return this.commonQueryService.checkType(part, CommonQueryService.ARCADIA_PREFIX + "NodeComponent");
        }
        return false;
    }

    public boolean isBehaviorPhysicalComponent(EObject eObject) {
        if (eObject instanceof PartUsage part) {
            return this.commonQueryService.checkType(part, CommonQueryService.ARCADIA_PREFIX + "BehaviorComponent");
        }
        return false;
    }

    public boolean isPhysicalActor(EObject eObject) {
        return (this.isBehaviorPhysicalComponent(eObject) || this.isNodePhysicalComponent(eObject))
                && commonQueryService.isComponentActor(eObject);
    }
}
