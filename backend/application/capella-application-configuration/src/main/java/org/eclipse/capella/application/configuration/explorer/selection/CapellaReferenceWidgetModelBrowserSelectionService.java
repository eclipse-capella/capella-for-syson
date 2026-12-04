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
package org.eclipse.capella.application.configuration.explorer.selection;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.capella.application.configuration.details.view.referencewidget.ICapellaReferenceWidgetProvider;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.core.api.IURLParser;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.emf.api.IViewAQLInterpreterFactory;
import org.eclipse.sirius.components.view.emf.form.api.IViewFormDescriptionSearchService;
import org.eclipse.sirius.components.view.widget.reference.ReferenceWidgetDescription;
import org.springframework.stereotype.Service;

/**
 * Restricts model-browser selection to the options offered by the originating Capella reference widget.
 *
 * @author gdaniel
 */
@Service
public class CapellaReferenceWidgetModelBrowserSelectionService {

    private final IObjectSearchService objectSearchService;

    private final IURLParser urlParser;

    private final IViewFormDescriptionSearchService viewFormDescriptionSearchService;

    private final IViewAQLInterpreterFactory viewAQLInterpreterFactory;

    private final List<ICapellaReferenceWidgetProvider> capellaReferenceWidgetProviders;

    public CapellaReferenceWidgetModelBrowserSelectionService(IObjectSearchService objectSearchService, IURLParser urlParser,
            IViewFormDescriptionSearchService viewFormDescriptionSearchService, IViewAQLInterpreterFactory viewAQLInterpreterFactory,
            List<ICapellaReferenceWidgetProvider> capellaReferenceWidgetProviders) {
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
        this.urlParser = Objects.requireNonNull(urlParser);
        this.viewFormDescriptionSearchService = Objects.requireNonNull(viewFormDescriptionSearchService);
        this.viewAQLInterpreterFactory = Objects.requireNonNull(viewAQLInterpreterFactory);
        this.capellaReferenceWidgetProviders = Objects.requireNonNull(capellaReferenceWidgetProviders);
    }

    /**
     * Returns whether the candidate is among the options of the reference widget identified by the model browser.
     *
     * @param modelBrowserId
     *         the model-browser representation identifier containing the owner and widget description identifiers
     * @param editingContext
     *         the editing context containing the owner, candidate and widget description
     * @param candidate
     *         the object whose selectability is checked
     * @return whether the candidate is an option, or {@code false} if the owner, description or provider cannot be resolved
     */
    public boolean isSelectable(String modelBrowserId, IEditingContext editingContext, Object candidate) {
        boolean result = false;
        Map<String, List<String>> parameters = this.urlParser.getParameterValues(modelBrowserId);
        Optional<Object> optionalOwner = parameters.getOrDefault("ownerId", List.of()).stream()
                .findFirst()
                .flatMap(ownerId -> this.objectSearchService.getObject(editingContext, ownerId));
        Optional<ReferenceWidgetDescription> optionalReferenceWidgetDescription = parameters.getOrDefault("descriptionId", List.of()).stream()
                .findFirst()
                .flatMap(descriptionId -> this.viewFormDescriptionSearchService.findFormElementDescriptionById(editingContext, descriptionId))
                .filter(ReferenceWidgetDescription.class::isInstance)
                .map(ReferenceWidgetDescription.class::cast);
        if (optionalOwner.isPresent() && optionalReferenceWidgetDescription.isPresent()) {
            // Create a variable manager with self set as the owner of the reference widget, this is required to evaluate the options with the correct context.
            VariableManager ownerVariables = new VariableManager();
            ownerVariables.put(RepresentationVariables.SELF.name(), optionalOwner.get());
            ownerVariables.put(CoreVariables.EDITING_CONTEXT.name(), editingContext);
            result = this.getReferenceOptions(optionalReferenceWidgetDescription.get(), editingContext, ownerVariables).contains(candidate);
        }
        return result;
    }

    private List<?> getReferenceOptions(ReferenceWidgetDescription description, IEditingContext editingContext, VariableManager ownerVariables) {
        if (EcoreUtil.getRootContainer(description) instanceof View view) {
            return this.capellaReferenceWidgetProviders.stream()
                    .filter(provider -> provider.canHandle(description))
                    .findFirst()
                    .map(provider -> provider.getReferenceOptions(description, this.viewAQLInterpreterFactory.createInterpreter(editingContext, view), ownerVariables))
                    .orElse(List.of());
        }
        return List.of();
    }
}
