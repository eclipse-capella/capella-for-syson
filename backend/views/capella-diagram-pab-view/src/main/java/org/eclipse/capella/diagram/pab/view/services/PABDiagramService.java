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

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;

/**
 * Checks the creation contexts of the Physical Architecture Blank diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramService {

    private final PAQueryService paQueryService = new PAQueryService();
    private final CommonQueryService commonQueryService = new CommonQueryService();

    public boolean canCreatePABDiagram(Element element) {
        return this.paQueryService.getPhysicalStructurePackage(element)
                .filter(structure -> structure == element || EcoreUtil.isAncestor(structure, element))
                .filter(structure -> element instanceof Package
                        || commonQueryService.isComponent(element)
                        || paQueryService.isNodePhysicalComponent(element)
                        || paQueryService.isBehaviorPhysicalComponent(element))
                .isPresent();
    }
}
