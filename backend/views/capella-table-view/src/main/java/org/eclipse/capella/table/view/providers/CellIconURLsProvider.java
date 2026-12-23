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
package org.eclipse.capella.table.view.providers;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlPackage;

/**
 *  * Provides a list of icon URLs to decorate table cells.
 *
 * @author ntinsalhi
 */
public class CellIconURLsProvider implements BiFunction<VariableManager, Object, List<String>> {

    private final CommonQueryService commonQueryService;

    public CellIconURLsProvider() {
        this.commonQueryService = new CommonQueryService();
    }

    @Override
    public List<String> apply(VariableManager variableManager, Object columnTargetObject) {
        // @technical-debt
        List<String> iconPath = List.of();

        EObject self = variableManager.get(RepresentationVariables.SELF.name(), EObject.class).orElse(null);
        if (self == null || columnTargetObject == null) {
            return iconPath;
        }

        if (columnTargetObject == SysmlPackage.eINSTANCE.getPartUsage()) {
            iconPath = this.resolveComponentIcon(self);
        } else if (columnTargetObject == SysmlPackage.eINSTANCE.getReferenceUsage()) {
            iconPath = this.resolvePortIcon(self);
        }

        return iconPath;
    }

    private List<String> resolveComponentIcon(EObject self) {
        List<String> iconPath = List.of();
        Optional<PartUsage> component = this.commonQueryService.getAllocatingComponent((ActionUsage) self);
        if (component.isPresent()) {
            iconPath = this.getAllocatingComponentIcon(component.get());
        }
        return iconPath;
    }

    private List<String> resolvePortIcon(EObject self) {
        List<String> iconPath = List.of();
        List<Feature> ports = this.commonQueryService.getFunctionPorts(self);

        if (ports.size() == 1) {
            iconPath = this.getFunctionPortIcon(ports.get(0));
        } else if (ports.size() > 1) {
            iconPath = List.of("/icons/full/obj16/FlowPort.svg");
        }

        return iconPath;
    }

    private List<String> getAllocatingComponentIcon(PartUsage component) {
        List<String> iconPath = List.of();

        if (this.commonQueryService.isComponentHumanActor(component)) {
            iconPath = List.of("/icons/full/obj16/ActorHuman.svg");
        } else if (this.commonQueryService.isComponentActor(component)) {
            iconPath = List.of("/icons/full/obj16/LogicalActor.svg");
        } else if (this.commonQueryService.isComponent(component)) {
            iconPath = List.of("/icons/full/obj16/LogicalComponent.svg");
        }

        return iconPath;
    }

    private List<String> getFunctionPortIcon(Feature port) {
        List<String> iconPath = List.of();

        if (this.commonQueryService.isInFeature(port)) {
            iconPath = List.of("/icons/full/obj16/FunctionInputPort.svg");
        } else if (this.commonQueryService.isOutFeature(port)) {
            iconPath = List.of("/icons/full/obj16/FunctionOutputPort.svg");
        }

        return iconPath;
    }
}
