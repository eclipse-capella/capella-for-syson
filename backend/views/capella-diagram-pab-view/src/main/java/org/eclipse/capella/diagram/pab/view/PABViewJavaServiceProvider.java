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

package org.eclipse.capella.diagram.pab.view;

import java.util.List;

import org.eclipse.capella.model.services.physical.architecture.PARepresentationReconnectToolServices;

import org.eclipse.capella.common.view.diagram.services.ShowRelatedElementsService;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramService;
import org.eclipse.capella.diagram.pab.view.services.PABRepresentationDropService;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationReconnectToolServices;
import org.eclipse.capella.model.services.physical.architecture.PARepresentationQueryService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.springframework.stereotype.Service;
import org.eclipse.syson.diagram.common.view.services.ViewLabelService;
import org.eclipse.syson.diagram.services.aql.DiagramMutationAQLService;
import org.eclipse.syson.diagram.services.aql.DiagramQueryAQLService;

/**
 * Provides the java services used by the Physical Architecture Blank diagram.
 *
 * @author tbezierslafosse
 */
@Service
public class PABViewJavaServiceProvider implements IJavaServiceProvider {
    @Override
    public List<Class<?>> getServiceClasses(View view) {
        if (view.getDescriptions().stream().anyMatch(description -> PABViewDiagramDescriptionProvider.DESCRIPTION_NAME.equals(description.getName()))) {
            return List.of(CommonQueryService.class,
                    CommonCreationService.class,
                    CommonDeletionService.class,
                    DiagramMutationExposeService.class,
                    DiagramMutationLabelService.class,
                    DiagramQueryLabelService.class,
                    DiagramMutationAQLService.class,
                    DiagramQueryAQLService.class,
                    ViewLabelService.class,
                    PABDiagramService.class,
                    PABRepresentationDropService.class,
                    PABDiagramSemanticCandidatesService.class,
                    PAMutationService.class,
                    PARepresentationReconnectToolServices.class,
                    TransverseRepresentationReconnectToolServices.class,
                    PARepresentationQueryService.class,
                    PAQueryService.class,
                    ShowRelatedElementsService.class);
        }
        return List.of();
    }
}
