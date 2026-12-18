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
package org.eclipse.capella.application.configuration.details.view.semanticbrowser;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.eclipse.capella.application.configuration.details.view.semanticbrowser.api.IReferencingElementsTreeDescriptionProvider;
import org.eclipse.capella.common.view.services.CapellaImagePathsService;
import org.eclipse.capella.common.view.services.api.ICapellaImagePathsService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.collaborative.api.IRepresentationSearchService;
import org.eclipse.sirius.components.core.CoreImageConstants;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.ILabelService;
import org.eclipse.sirius.components.forms.WidgetIdProvider;
import org.eclipse.sirius.components.forms.components.TreeComponent;
import org.eclipse.sirius.components.forms.description.TreeDescription;
import org.eclipse.sirius.components.representations.Success;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationMetadataSearchService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FlowUsage;
import org.springframework.stereotype.Service;

/**
 * Provides the definition of the tree widget for the "Referencing Elements" panel in the Semantic Browser view.
 *
 * @author ntinsalhi
 */
@Service
public class ReferencingElementsTreeDescriptionProvider implements IReferencingElementsTreeDescriptionProvider {

    private static final String WIDGET_ID = "semanticBrowser/incoming";

    private static final String TITLE = "Referencing Elements";

    private static final String WIDGET_ICON_URL = "/related-elements/west_black_24dp.svg";

    private static final String FOLDER_ICON_URL = "/related-elements/folder_black_24dp.svg";

    private final IIdentityService identityService;

    private final ILabelService labelService;

    private final ICapellaImagePathsService capellaImagePathsService;

    private final SemanticBrowserService semanticBrowserService;

    private final CommonQueryService commonQueryService;

    public ReferencingElementsTreeDescriptionProvider(IIdentityService identityService, ILabelService labelService,
            IRepresentationMetadataSearchService representationMetadataSearchService,
            IRepresentationSearchService representationSearchService) {
        this.identityService = Objects.requireNonNull(identityService);
        this.labelService = Objects.requireNonNull(labelService);
        this.capellaImagePathsService = new CapellaImagePathsService(labelService);
        this.commonQueryService = new CommonQueryService();
        this.semanticBrowserService = new SemanticBrowserService(representationMetadataSearchService, identityService, representationSearchService);
    }

    @Override
    public TreeDescription getTreeDescription() {
        return TreeDescription.newTreeDescription(WIDGET_ID)
                .idProvider(new WidgetIdProvider())
                .targetObjectIdProvider(this::getTargetObjectIdProvider)
                .diagnosticsProvider(variableManager -> List.of())
                .kindProvider(variableManager -> "")
                .messageProvider(variableManager -> "")
                .labelProvider(variableManager -> TITLE)
                .iconURLProvider(variableManager -> List.of(WIDGET_ICON_URL))
                .nodeIdProvider(this::getNodeId)
                .nodeLabelProvider(this::getNodeLabel)
                .nodeIconURLProvider(this::getNodeImageURL)
                .nodeEndIconsURLProvider(variableManager -> List.of())
                .nodeKindProvider(this::getNodeKind)
                .nodeSelectableProvider(this::isNodeSelectable)
                .childrenProvider(this::getIncomingChildren)
                .expandedNodeIdsProvider(this.semanticBrowserService::collectExpandedNodeIndexes)
                .isCheckableProvider(variableManager -> false)
                .checkedValueProvider(variableManager -> false)
                .newCheckedValueHandler((variableManager, newValue) -> new Success())
                .build();
    }

    private String getTargetObjectIdProvider(VariableManager variableManager) {
        return variableManager.get(RepresentationVariables.SELF.name(), Object.class).map(this.identityService::getId).orElse(null);
    }

    private String getNodeId(VariableManager variableManager) {
        String result = null;
        var self = variableManager.get(RepresentationVariables.SELF.name(), Object.class).orElse(null);
        if (self instanceof String) {
            result = "category/" + self;
        } else if (self != null) {
            result = this.identityService.getId(self);
        }
        return result;
    }

    private String getNodeLabel(VariableManager variableManager) {
        String result = null;
        var self = variableManager.get(RepresentationVariables.SELF.name(), Object.class).orElse(null);
        if (self instanceof String string) {
            result = variableManager.get(TreeComponent.ROOT_VARIABLE, Element.class)
                    .map(root -> this.semanticBrowserService.getCategoryLabel(root, string))
                    .orElse(string);
        } else if (self != null) {
            result = this.labelService.getStyledLabel(self).toString();
        }
        return result;
    }

    private List<String> getNodeImageURL(VariableManager variableManager) {
        List<String> result = List.of(CoreImageConstants.DEFAULT_SVG);
        var self = variableManager.get(RepresentationVariables.SELF.name(), Object.class).orElse(null);
        if (self instanceof String) {
            result = List.of(FOLDER_ICON_URL);
        } else if (self != null) {
            if (self instanceof EObject eObject
                    && this.commonQueryService.isArcadiaElement(eObject)) {
                result = this.capellaImagePathsService.getImagePaths(self);
            } else {
                result = this.labelService.getImagePaths(self);
            }
        }
        return result;
    }

    private String getNodeKind(VariableManager variableManager) {
        String result = null;
        var self = variableManager.get(RepresentationVariables.SELF.name(), Object.class).orElse(null);
        if (self != null) {
            result = this.identityService.getKind(self);
        }
        return result;
    }

    private boolean isNodeSelectable(VariableManager variableManager) {
        return variableManager.get(RepresentationVariables.SELF.name(), EObject.class).isPresent();
    }

    private List<?> getIncomingChildren(VariableManager variableManager) {
        var self = variableManager.get(RepresentationVariables.SELF.name(), Object.class);
        var root = variableManager.get(TreeComponent.ROOT_VARIABLE, EObject.class);
        var ancestors = variableManager.get(TreeComponent.ANCESTORS_VARIABLE, List.class);
        if (root.isPresent() && self.isPresent() && ancestors.isPresent()) {
            return this.getIncomingChildren(self.get(), root.get(), ancestors.get());
        } else {
            return List.of();
        }
    }

    private List<?> getIncomingChildren(Object self, EObject root, List<?> ancestors) {
        List<Object> result = new ArrayList<>();
        if (ancestors.isEmpty()) {
            if (root.equals(self)) {
                result.addAll(this.semanticBrowserService.getReferencingElementsCategories(root));
            }
        } else if (self instanceof String category) {
            result.addAll(this.semanticBrowserService.getReferencingCategoryElements(root, category));
        } else {
            if (this.commonQueryService.isFunction(root)
                    && self instanceof FlowUsage flowUsage) {
                result.addAll(this.semanticBrowserService.getFunctionalExchangeCategoryReferencedBy(flowUsage));
            }
        }

        return result;
    }
}
