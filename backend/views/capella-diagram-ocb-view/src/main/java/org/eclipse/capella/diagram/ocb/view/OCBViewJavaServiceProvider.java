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
package org.eclipse.capella.diagram.ocb.view;

import java.util.List;

import org.eclipse.capella.common.view.diagram.services.OARepresentationDropServices;
import org.eclipse.capella.common.view.diagram.services.ShowRelatedElementsService;
import org.eclipse.capella.diagram.ocb.view.services.OCBDiagramCreationService;
import org.eclipse.capella.diagram.ocb.view.services.OCBDiagramGraphicalDropService;
import org.eclipse.capella.diagram.ocb.view.services.OCBDiagramSemanticCandidatesService;
import org.eclipse.capella.diagram.ocb.view.services.OCBDiagramService;
import org.eclipse.capella.model.services.operational.analysis.OAMutationService;
import org.eclipse.capella.model.services.operational.analysis.OAQueryService;
import org.eclipse.capella.model.services.operational.analysis.OARepresentationMutationService;
import org.eclipse.capella.model.services.operational.analysis.OARepresentationQueryService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationMutationService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationReconnectToolServices;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.eclipse.syson.diagram.common.view.services.ViewLabelService;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryElementService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.diagram.services.aql.DiagramMutationAQLService;
import org.eclipse.syson.diagram.services.aql.DiagramQueryAQLService;
import org.eclipse.syson.model.services.aql.ModelMutationAQLService;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.services.LabelService;
import org.eclipse.syson.services.UtilService;
import org.eclipse.syson.tree.services.aql.TreeQueryAQLService;
import org.springframework.stereotype.Service;

/**
 * OCB Java service provider.
 *
 * @author tbezierslafosse
 */
@Service
public class OCBViewJavaServiceProvider implements IJavaServiceProvider {

    @Override
    public List<Class<?>> getServiceClasses(View view) {
        var descriptions = view.getDescriptions();
        var optDescription = descriptions.stream()
                .filter(desc -> OCBViewDiagramDescriptionProvider.DESCRIPTION_NAME.equals(desc.getName()))
                .findFirst();
        if (optDescription.isPresent()) {
            return List.of(LabelService.class,
                    UtilService.class,
                    OAQueryService.class,
                    OARepresentationDropServices.class,
                    OCBDiagramGraphicalDropService.class,
                    OAMutationService.class,
                    OARepresentationQueryService.class,
                    OARepresentationMutationService.class,
                    TransverseRepresentationReconnectToolServices.class,
                    CommonCreationService.class,
                    CommonDeletionService.class,
                    CommonUpdateService.class,
                    CommonQueryService.class,
                    TransverseRepresentationMutationService.class,
                    DiagramMutationAQLService.class,
                    DiagramQueryAQLService.class,
                    DiagramMutationLabelService.class,
                    DiagramQueryElementService.class,
                    DiagramQueryLabelService.class,
                    DiagramMutationExposeService.class,
                    ShowRelatedElementsService.class,
                    ModelMutationAQLService.class,
                    ModelQueryAQLService.class,
                    TreeQueryAQLService.class,
                    ViewLabelService.class,
                    OCBDiagramService.class,
                    OCBDiagramCreationService.class,
                    OCBDiagramSemanticCandidatesService.class);
        }
        return List.of();
    }
}
