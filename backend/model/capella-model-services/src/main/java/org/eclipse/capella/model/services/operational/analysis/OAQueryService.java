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
package org.eclipse.capella.model.services.operational.analysis;

import java.util.List;
import java.util.Optional;

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;

/**
 * Operational Analysis (OA) related query service. It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author frouene
 */
public class OAQueryService {

    private final CommonQueryService commonQueryService;

    public OAQueryService() {
        this.commonQueryService = new CommonQueryService();
    }

    /**
     * Checks Interaction endpoints, rejecting the same activity, ancestor targets, and descendant targets.
     * Specializes the common Functional Exchange validation for Operational Activities and their ports.
     */
    public boolean canCreateInteractionOA(Feature source, Feature target) {
        var sourceActivity = EMFUtils.getFirstAncestor(ActionUsage.class, source, this::isOperationalActivity);
        var targetActivity = EMFUtils.getFirstAncestor(ActionUsage.class, target, this::isOperationalActivity);
        boolean valid = sourceActivity.isPresent() && targetActivity.isPresent();
        if (valid) {
            valid = !EcoreUtil.isAncestor(targetActivity.get(), sourceActivity.get()) && !EcoreUtil.isAncestor(sourceActivity.get(), targetActivity.get());
        }
        return valid;
    }

    public List<PartUsage> getComponents(Element self) {
        return this.commonQueryService.getComponents(self).stream()
                .filter(component -> this.commonQueryService.isInPerspective(component, ArcadiaEngineeringPerspective.OperationalAnalysis))
                .toList();
    }

    /**
     * Returns the component source of a component exchange.
     * <p>
     * OA diagrams do not display ports on components, which are the actual sources of component exchange. This method allows to represent component exchange between components instead of ports.
     * </p>
     *
     * @param interfaceUsage
     *         the component exchange the return the source from
     * @return the component source of the provided component exchange
     */
    public PartUsage getComponentExchangeSourceOA(InterfaceUsage interfaceUsage) {
        return Optional.ofNullable(this.commonQueryService.getComponentExchangeSource(interfaceUsage))
                .map(Element::getOwner)
                .filter(this.commonQueryService::isComponent)
                .map(PartUsage.class::cast)
                .orElse(null);
    }

    /**
     * Returns the component target of a component exchange.
     * <p>
     * OA diagrams do not display ports on components, which are the actual targets of component exchange. This method allows to represent component exchange between components instead of ports.
     * </p>
     *
     * @param interfaceUsage
     *         the component exchange the return the target from
     * @return the component target of the provided component exchange
     */
    public PartUsage getComponentExchangeTargetOA(InterfaceUsage interfaceUsage) {
        return Optional.ofNullable(this.commonQueryService.getComponentExchangeTarget(interfaceUsage))
                .map(Element::getOwner)
                .filter(this.commonQueryService::isComponent)
                .map(PartUsage.class::cast)
                .orElse(null);
    }

    public List<FlowUsage> getFunctionalExchangesOA(EObject eObject) {
        return this.commonQueryService.getFunctionalExchanges(eObject).stream()
                .filter(functionalExchange -> this.commonQueryService.isInPerspective(functionalExchange, ArcadiaEngineeringPerspective.OperationalAnalysis))
                .toList();
    }

    public boolean isOperationalActivity(EObject eObject) {
        return eObject instanceof Element element
                && this.commonQueryService.isFunction(element)
                && this.commonQueryService.isInPerspective(element, ArcadiaEngineeringPerspective.OperationalAnalysis);
    }

    public List<ActionUsage> getOperationalActivities(EObject eObject) {
        return this.commonQueryService.getFunctions(eObject).stream()
                .filter(this::isOperationalActivity)
                .toList();
    }

    public List<ActionUsage> getSubOperationalActivities(Element parent) {
        return this.commonQueryService.getSubFunctions(parent).stream()
                .filter(this::isOperationalActivity)
                .toList();
    }
}
