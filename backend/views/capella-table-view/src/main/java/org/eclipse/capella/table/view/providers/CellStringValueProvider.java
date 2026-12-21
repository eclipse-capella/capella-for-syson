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
import java.util.stream.Collectors;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.SysmlPackage;

/**
 * Provides string value of a cell in function table.
 *
 * @author ntinsalhi
 */
public class CellStringValueProvider implements BiFunction<VariableManager, Object, String> {

    private final CommonQueryService commonQueryService;

    public CellStringValueProvider() {
        this.commonQueryService = new CommonQueryService();
    }

    @Override
    public String apply(VariableManager variableManager, Object columnTargetObject) {
        EObject self = variableManager.get(RepresentationVariables.SELF.name(), EObject.class).orElse(null);
        if (self == null || columnTargetObject == null) {
            return "";
        }

        String cellValue = "";

        if (columnTargetObject == SysmlPackage.eINSTANCE.getPartUsage()) {
            var optComponent = this.commonQueryService.getAllocatingComponent((ActionUsage) self);
            cellValue = optComponent
                    .map(Element::getDeclaredName)
                    .orElse("");

        } else if (columnTargetObject == SysmlPackage.eINSTANCE.getReferenceUsage()) {
            cellValue = this.formatSysmlElements(this.commonQueryService.getFunctionPorts(self));

        } else if (columnTargetObject == SysmlPackage.eINSTANCE.getLiteralString()) {
            cellValue = this.commonQueryService.getArcadiaElementDescription(self);

        } else if (columnTargetObject == SysmlPackage.eINSTANCE.getOwningMembership()) {
            var optionalFunctionStatus = Optional.ofNullable(this.commonQueryService.getStatus((ActionUsage) self));
            cellValue = optionalFunctionStatus.map(Element::getDeclaredName).orElse("");
        }

        return cellValue;
    }

    private String formatSysmlElements(List<? extends Element > elements) {
        if (elements == null || elements.isEmpty()) {
            return "";
        }

        return elements.stream()
                .map(Element::getDeclaredName)
                .collect(Collectors.joining(", ", "", ""));
    }
}
