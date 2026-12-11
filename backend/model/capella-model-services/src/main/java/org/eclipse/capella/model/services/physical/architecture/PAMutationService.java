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

import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonNamingService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;

/**
 * Physical Architecture (PA) related mutation service.
 * It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author frouene
 */
public class PAMutationService {

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final CommonNamingService commonNamingService = new CommonNamingService();

    private final ArcadiaLibraryServices arcadiaLibraryServices = new ArcadiaLibraryServices();

    private final MetamodelMutationElementService metamodelMutationElementService = new MetamodelMutationElementService();

    /**
     * Creates a Node Physical Component in the selected component or in the physical system.
     *
     * @param parent
     *         the selected semantic element
     * @return the newly created Node Physical Component
     * @throws IllegalStateException
     *         if the physical system or its Structure package is missing
     */
    public PartUsage createNodePhysicalComponentPA(Element parent) {
        Element targetContainer = parent;
        if (!this.paQueryService.canCreatePhysicalNodeComponent(parent)) {
            var structurePackage = this.paQueryService.getPhysicalStructurePackage(parent)
                    .orElseThrow(() -> new IllegalStateException("The physical architecture Structure package is missing"));
            targetContainer = this.commonQueryService.getRootSystem(structurePackage)
                    .orElseThrow(() -> new IllegalStateException("The physical system is missing from the Structure package"));
        }
        var component = SysmlFactory.eINSTANCE.createPartUsage();
        this.metamodelMutationElementService.addChildInParent(targetContainer, component);
        this.metamodelMutationElementService.initialize(component);
        this.arcadiaLibraryServices.typeWithArcadiaNodeComponent(component);
        this.commonNamingService.setElementDefaultDeclaredName(component, "PC");
        return component;
    }

    /**
     * Creates a non-human Node Physical Actor in the selected valid component, or in the physical Structure package.
     *
     * @param parent the diagram context or selected component
     * @return the new Node Physical Actor
     * @throws IllegalStateException if the physical Structure package is missing
     */
    public PartUsage createNodePhysicalActorPA(Element parent) {
        Element targetContainer = parent;
        if (!this.paQueryService.canCreateNodePhysicalActor(parent)) {
            targetContainer = this.paQueryService.getPhysicalStructurePackage(parent)
                    .orElseThrow(() -> new IllegalStateException("The physical architecture Structure package is missing"));
        }
        var actor = SysmlFactory.eINSTANCE.createPartUsage();
        this.metamodelMutationElementService.addChildInParent(targetContainer, actor);
        this.metamodelMutationElementService.initialize(actor);
        this.arcadiaLibraryServices.typeWithArcadiaNodeComponent(actor);
        new CommonUpdateService().setBooleanAttribute(actor, CommonQueryService.ARCADIA_PREFIX + CommonQueryService.ARCADIA_COMPONENT,
                CommonQueryService.ARCADIA_IS_ACTOR, true);
        this.commonNamingService.setElementDefaultDeclaredName(actor, "PA");
        return actor;
    }

}
