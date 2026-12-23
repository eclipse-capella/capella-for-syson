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

import java.util.List;
import java.util.Map;

import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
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
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.springframework.stereotype.Service;

/**
 * Provides and edits the components deployed on a physical host.
 *
 * @author tbezierslafosse
 */
@Service
public class DeployedComponentsReferenceWidgetProvider implements ICapellaReferenceWidgetProvider {

    public static final String WIDGET_NAME = "DeployedComponentsWidget";

    public static final String REFERENCE_NAME = "deployedComponents";

    private static final String ERROR_MSG = "The selected components cannot be deployed on this host.";

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final PAQueryService paQueryService = new PAQueryService();

    private final PAMutationService paMutationService = new PAMutationService();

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
        if (variableManager.getVariables().get(RepresentationVariables.SELF.name()) instanceof PartUsage host) {
            return this.commonQueryService.getArcadiaPerspective(host).stream()
                    .flatMap(perspective -> this.paQueryService.getPhysicalStructurePackage(host).stream()
                            .flatMap(structure -> this.commonQueryService.getAllReachableInResource(structure, SysmlPackage.eINSTANCE.getPartUsage()).stream())
                            .filter(this.commonQueryService::isBehaviorComponent)
                            .map(PartUsage.class::cast)
                            .filter(part -> this.commonQueryService.isInPerspective(part, perspective))
                            .filter(this.paQueryService::canDeployComponent))
                    .toList();
        }
        return List.of();
    }

    @Override
    public List<?> getReferenceValue(ReferenceWidgetDescription referenceDescription, AQLInterpreter interpreter, VariableManager variableManager) {
        Object object = variableManager.getVariables().get(VariableManager.SELF);
        if (object instanceof PartUsage host) {
            return this.paQueryService.getDeployedComponents(host);
        }
        return List.of();
    }

    @Override
    public IStatus handleAdd(ReferenceWidgetDescription referenceDescription, EObject owner, List<Object> newValues) {
        if (owner instanceof PartUsage host && newValues.stream().allMatch(PartUsage.class::isInstance)
                && this.paMutationService.deployBehaviorComponents(host, newValues.stream().map(PartUsage.class::cast).toList())) {
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure(ERROR_MSG);
    }

    @Override
    public IStatus handleSet(ReferenceWidgetDescription referenceDescription, EObject owner, Object newValue) {
        return new Failure(ERROR_MSG);
    }

    @Override
    public IStatus handleRemove(ReferenceWidgetDescription referenceDescription, EObject owner, Object value) {
        if (owner instanceof PartUsage host && value instanceof PartUsage component) {
            this.paMutationService.removeDeployedComponents(host, List.of(component));
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure(ERROR_MSG);
    }

    @Override
    public EClass getType() {
        return SysmlPackage.eINSTANCE.getPartUsage();
    }

    @Override
    public IStatus handleClear(ReferenceWidgetDescription referenceDescription, EObject owner) {
        if (owner instanceof PartUsage host) {
            this.paMutationService.removeDeployedComponents(host, this.paQueryService.getDeployedComponents(host));
            return new Success(ChangeKind.SEMANTIC_CHANGE, Map.of());
        }
        return new Failure(ERROR_MSG);
    }

}
