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
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.springframework.stereotype.Service;

/**
 * Provide the source and target reference widget content.
 *
 * @author fbarbin
 */
@Service
public class FunctionalExchangeFunctionsReferenceWidgetProvider implements ICapellaReferenceWidgetProvider {

    public static final String WIDGET_NAME = "SourceAndTargetFunctionWidget";

    private static final String ERROR_MSG = "Something went wrong while removing the function";

    private final CommonQueryService commonQueryService;

    public FunctionalExchangeFunctionsReferenceWidgetProvider() {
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
        if (object instanceof Element element) {
            return this.commonQueryService.getArcadiaPerspective(element).stream()
                    .flatMap(perspective -> this.commonQueryService.getFunctions(element).stream()
                            .filter(function -> this.commonQueryService.isInPerspective(function, perspective)))
                    .toList();
        }
        return List.of();
    }

    @Override
    public List<?> getReferenceValue(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        List<?> returnValue = List.of();
        Object object = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        if (object instanceof FlowUsage flowUsage) {
            if (ARCADIA_SOURCE.equals(referenceDescription.getReferenceNameExpression())) {
                returnValue = Optional.ofNullable(this.commonQueryService.getFunctionalExchangeSourceFunction(flowUsage)).stream().toList();
            } else if (ARCADIA_TARGET.equals(referenceDescription.getReferenceNameExpression())) {
                returnValue = Optional.ofNullable(this.commonQueryService.getFunctionalExchangeTargetFunction(flowUsage)).stream().toList();
            }
        }
        return returnValue;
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
        // Not implemented yet : It is not clear what we should do on source or target feature. Indeed, they should
        // reference a function parameter typed by an ExchangeItem.
        return new Failure(ERROR_MSG);
    }

    @Override
    public EClass getType() {
        return SysmlPackage.eINSTANCE.getActionUsage();
    }

    @Override
    public IStatus handleClear(ReferenceWidgetDescription referenceDescription, EObject owner) {
        // Not implemented yet : It is not clear what we should do on source or target feature. Indeed, they should
        // reference a function parameter typed by an ExchangeItem.
        return new Failure(ERROR_MSG);
    }

}
