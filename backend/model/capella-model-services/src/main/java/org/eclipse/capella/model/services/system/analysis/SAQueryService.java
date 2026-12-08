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
package org.eclipse.capella.model.services.system.analysis;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.OccurrenceUsage;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.Usage;

/**
 * System Analysis (SA) related mutation service.
 * It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author frouene
 */
public class SAQueryService {

    private final CommonQueryService commonQueryService;

    public SAQueryService() {
        this.commonQueryService = new CommonQueryService();
    }

    public boolean canCreateCapabilityExploitation(Usage mission, Usage capability) {
        return this.commonQueryService.isMission(mission) && this.commonQueryService.isCapability(capability)
                && !this.getExploitedCapabilities(mission).contains(capability);
    }

    public List<OccurrenceUsage> getExploitedCapabilities(Usage mission) {
        return this.commonQueryService.getFeatureReferenceValue(mission, CommonQueryService.ARCADIA_EXPLOITED_CAPABILITIES).stream()
                .filter(this.commonQueryService::isCapability)
                .map(OccurrenceUsage.class::cast)
                .toList();
    }

    public List<PartUsage> getComponents(Element self) {
        return this.commonQueryService.getComponents(self).stream()
                .filter(component -> this.commonQueryService.isInPerspective(component, ArcadiaEngineeringPerspective.SystemAnalysis))
                .toList();
    }

    /**
     * Returns the system of interest.
     * <p>
     * Note that the <i>System Analysis</i> perspective contains a unique system of interest (the first non actor component under the structure package).
     *
     * @param self
     *         the contextual element
     * @return the system of interest
     */
    public Optional<PartUsage> getSystemOfInterest(Element self) {
        return this.getComponents(self).stream()
                .filter(this.commonQueryService::isRootSystem)
                .findFirst();
    }

    public List<PartUsage> getActors(Element self) {
        return this.getComponents(self).stream()
                .filter(this.commonQueryService::isComponentActor)
                .toList();
    }

    public boolean isSystemFunction(EObject eObject) {
        return eObject instanceof Element element
                && this.commonQueryService.isFunction(element)
                && this.commonQueryService.isInPerspective(element, ArcadiaEngineeringPerspective.SystemAnalysis);
    }

    public boolean isSystemActor(PartUsage partUsage) {
        return this.commonQueryService.isComponent(partUsage)
                && this.commonQueryService.isInPerspective(partUsage, ArcadiaEngineeringPerspective.SystemAnalysis);
    }



    public List<ActionUsage> getSystemFunctions(EObject context) {
        if (!(context instanceof ActionUsage activity)) {
            return List.of();
        }

        List<ActionUsage> activities = this.commonQueryService.getDescendants(activity, this::isSystemFunction).stream()
                .map(ActionUsage.class::cast)
                .collect(Collectors.toList());

        boolean isRootFunction = this.commonQueryService.getFunctionsPackage(activity)
                .flatMap(this.commonQueryService::getRootFunction)
                .map(rootFunction -> rootFunction == activity)
                .orElse(false);

        if (!isRootFunction) {
            activities.addFirst(activity);
        }

        return activities;
    }
}
