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

    public List<PartUsage> getPhysicalComponentCandidates(Element self) {
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> this.commonQueryService.getAllReachableInResource(structure, SysmlPackage.eINSTANCE.getPartUsage()).stream()
                        .filter(PartUsage.class::isInstance)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .filter(this.paQueryService::isPhysicalComponent)
                        .toList())
                .orElse(List.of());
    }

    public List<PartUsage> getPhysicalActorCandidates(Element self) {
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> this.commonQueryService.getAllReachableInResource(structure, SysmlPackage.eINSTANCE.getPartUsage()).stream()
                        .filter(PartUsage.class::isInstance)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .filter(this.paQueryService::isNodePhysicalActor)
                        .toList())
                .orElse(List.of());
    }
}
