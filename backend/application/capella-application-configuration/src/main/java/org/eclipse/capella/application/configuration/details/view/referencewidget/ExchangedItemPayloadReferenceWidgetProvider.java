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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.collaborative.api.ChangeKind;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.Failure;
import org.eclipse.sirius.components.representations.IStatus;
import org.eclipse.sirius.components.representations.Success;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.widget.reference.ReferenceWidgetDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.ItemUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.springframework.stereotype.Service;

/**
 * Provide the functional exchange exchangedItem reference widget content.
 *
 * @author fbarbin
 */
@Service
public class ExchangedItemPayloadReferenceWidgetProvider implements ICapellaReferenceWidgetProvider {

    public static final String WIDGET_NAME = "FunctionalExchangeExchangeItemWidget";

    private static final String PAYLOAD_QUALIFIED_NAME = "Arcadia::FunctionalExchange::payload";

    private static final String ERROR_MSG = "Something went wrong while deleting the exchange item payload";

    private final CommonQueryService commonQueryService;

    private final CommonUpdateService commonUpdateService;

    public ExchangedItemPayloadReferenceWidgetProvider() {
        this.commonQueryService = new CommonQueryService();
        this.commonUpdateService = new CommonUpdateService();
    }

    @Override
    public boolean canHandle(ReferenceWidgetDescription referenceDescription) {
        return (ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + WIDGET_NAME).equals(referenceDescription.getName());
    }

    @Override
    public boolean isMany() {
        return true;
    }

    @Override
    public List<?> getReferenceOptions(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        Object object = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        if (object instanceof Element element) {
            return this.commonQueryService.getArcadiaPerspective(element).stream()
                    .flatMap(perspective -> this.commonQueryService.getExchangeItems(element).stream()
                            .filter(ei -> this.commonQueryService.isInPerspective(ei, perspective))
                            .filter(ei -> !this.commonQueryService.isFunctionPort(ei)))
                    .toList();
        }
        return List.of();
    }

    @Override
    public List<?> getReferenceValue(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        Object object = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        if (object instanceof FlowUsage flowUsage) {
            return this.commonQueryService.getFunctionalExchangePayload(flowUsage);
        }
        return List.of();
    }

    @Override
    public IStatus handleAdd(ReferenceWidgetDescription referenceDescription, EObject owner, List<Object> newValues) {
        if (owner instanceof FlowUsage flowUsage && newValues.stream().allMatch(ItemUsage.class::isInstance)) {
            var currentValues = this.commonQueryService.getFunctionalExchangePayload(flowUsage);
            if (newValues.stream().anyMatch(value -> !currentValues.contains(value))) {
                var values = Stream.concat(currentValues.stream(), newValues.stream().map(ItemUsage.class::cast)).distinct().toList();
                this.commonUpdateService.updatePayload(flowUsage, PAYLOAD_QUALIFIED_NAME, values);
            }
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure("The selected values cannot be added to this reference.");
    }

    @Override
    public IStatus handleSet(ReferenceWidgetDescription referenceDescription, EObject owner, Object newValue) {
        return new Failure("Setting this reference is not supported.");
    }

    @Override
    public IStatus handleRemove(ReferenceWidgetDescription referenceDescription, EObject owner, Object value) {
        if (owner instanceof FlowUsage flowUsage && value instanceof ItemUsage itemUsage) {
            var values = new ArrayList<>(this.commonQueryService.getFunctionalExchangePayload(flowUsage));
            values.remove(itemUsage);
            this.commonUpdateService.updatePayload(flowUsage, PAYLOAD_QUALIFIED_NAME, values);
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure(ERROR_MSG);
    }

    @Override
    public EClass getType() {
        return SysmlPackage.eINSTANCE.getItemUsage();
    }

    @Override
    public IStatus handleClear(ReferenceWidgetDescription referenceDescription, EObject owner) {
        if (owner instanceof FlowUsage flowUsage) {
            this.commonUpdateService.updatePayload(flowUsage, PAYLOAD_QUALIFIED_NAME, List.of());
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure(ERROR_MSG);
    }

}
