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
package org.eclipse.capella.application.configuration.details.view.referencewidget;

import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_SOURCE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_TARGET;

import java.util.List;
import java.util.Optional;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.Failure;
import org.eclipse.sirius.components.representations.IStatus;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.widget.reference.ReferenceWidgetDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.springframework.stereotype.Service;

/**
 * Provide the component exchange source and target reference widget content.
 *
 * @author fbarbin
 * @author gdaniel
 */
@Service
public class ComponentExchangeComponentsReferenceWidgetProvider implements ICapellaReferenceWidgetProvider {

    public static final String WIDGET_NAME = "SourceAndTargetComponentWidget";

    private final CommonQueryService commonQueryService;

    public ComponentExchangeComponentsReferenceWidgetProvider() {
        this.commonQueryService = new CommonQueryService();
    }

    @Override
    public boolean canHandle(ReferenceWidgetDescription referenceDescription) {
        return (ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + WIDGET_NAME).equals(referenceDescription.getName());
    }

    @Override
    public boolean isMany() {
        return false;
    }

    @Override
    public List<?> getReferenceOptions(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        Object object = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        if (object instanceof EObject eObject) {
            return this.commonQueryService.getComponents(eObject);
        }
        return List.of();
    }

    @Override
    public List<?> getReferenceValue(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        List<?> values = List.of();
        Object object = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        if (object instanceof InterfaceUsage interfaceUsage) {
            if (ARCADIA_SOURCE.equals(referenceDescription.getReferenceNameExpression())) {
                values = Optional.ofNullable(this.commonQueryService.getComponentExchangeSource(interfaceUsage))
                        .map(Element::getOwner)
                        .filter(element -> this.commonQueryService.isComponent(element) || this.commonQueryService.isBehaviorComponent(element) || this.commonQueryService.isNodeComponent(element))
                        .stream()
                        .toList();
            } else if (ARCADIA_TARGET.equals(referenceDescription.getReferenceNameExpression())) {
                values = Optional.ofNullable(this.commonQueryService.getComponentExchangeTarget(interfaceUsage))
                        .map(Element::getOwner)
                        .filter(element -> this.commonQueryService.isComponent(element) || this.commonQueryService.isBehaviorComponent(element) || this.commonQueryService.isNodeComponent(element))
                        .stream()
                        .toList();
            }
        }
        return values;
    }

    @Override
    public IStatus handleAdd(ReferenceWidgetDescription referenceDescription, EObject owner, List<Object> newValues) {
        return new Failure("Adding values to this reference is not supported.");
    }

    @Override
    public IStatus handleSet(ReferenceWidgetDescription referenceDescription, EObject owner, Object newValue) {
        return new Failure("Setting this reference is not supported.");
    }

    @Override
    public IStatus handleRemove(ReferenceWidgetDescription referenceDescription, EObject owner, Object value) {
        return new Failure("Removing values from this reference is not supported.");
    }

    @Override
    public EClass getType() {
        return SysmlPackage.eINSTANCE.getPartUsage();
    }

    @Override
    public IStatus handleClear(ReferenceWidgetDescription referenceDescription, EObject owner) {
        return new Failure("Clearing this reference is not supported.");
    }

}
