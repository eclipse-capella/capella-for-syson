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

package org.eclipse.capella.diagram.pab.view.services;

import java.util.List;

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlPackage;

/**
 * Semantic candidates services of the PAB diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramSemanticCandidatesService {

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    public List<ActionUsage> getFunctionCandidates(Element self) {
        List<ActionUsage> result = List.of();
        if (self instanceof PartUsage component && this.paQueryService.canAllocatePhysicalFunction(component)) {
            // Sub-functions retain their allocation, but appear under their parent when both share the same allocator.
            // Exclude them here to avoid displaying them again directly inside the component.
            result = this.commonQueryService.getAllocatedFunctions(component).stream()
                    .filter(function -> this.commonQueryService.getParentFunction(function)
                            .flatMap(this.paQueryService::getPhysicalFunctionAllocatingComponent)
                            .filter(component::equals).isEmpty())
                    .toList();
        } else if (self instanceof ActionUsage function) {
            var allocatingComponent = this.paQueryService.getPhysicalFunctionAllocatingComponent(function);
            if (allocatingComponent.isPresent()) {
                result = this.commonQueryService.getSubFunctions(function).stream()
                        .filter(child -> this.paQueryService.getPhysicalFunctionAllocatingComponent(child).equals(allocatingComponent))
                        .toList();
            }
        }
        return result;
    }

    /**
     * Returns the Behavior components deployed on the selected host.
     */
    public List<PartUsage> getDeployedBehaviorComponentCandidates(PartUsage host) {
        return this.paQueryService.getDeployedComponents(host).stream()
                .filter(this.commonQueryService::isBehaviorComponent)
                .toList();
    }

    public List<PartUsage> getBehaviorComponentCandidates(Element self) {
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> this.commonQueryService.getAllReachableInResource(structure, SysmlPackage.eINSTANCE.getPartUsage()).stream()
                        .filter(this.commonQueryService::isBehaviorComponent)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .filter(component -> this.paQueryService.getDeployingHost(component).isEmpty())
                        .toList())
                .orElse(List.of());
    }

    public List<PartUsage> getPhysicalComponentCandidates(Element self) {
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> this.commonQueryService.getAllReachableInResource(structure, SysmlPackage.eINSTANCE.getPartUsage()).stream()
                        .filter(PartUsage.class::isInstance)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .filter(this.paQueryService::isNodePhysicalComponent)
                        .toList())
                .orElse(List.of());
    }
}
