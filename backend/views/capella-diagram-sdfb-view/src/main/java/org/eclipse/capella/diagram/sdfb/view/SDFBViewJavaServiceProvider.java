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

package org.eclipse.capella.diagram.sdfb.view;

import java.util.List;

import org.eclipse.capella.common.view.diagram.services.SARepresentationDropServices;
import org.eclipse.capella.common.view.diagram.services.ShowRelatedElementsService;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramCreationService;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramGraphicalDropService;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramSemanticCandidatesService;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationQueryService;
import org.eclipse.capella.model.transverse.services.TransverseRepresentationReconnectToolServices;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.eclipse.syson.diagram.common.view.services.ViewLabelService;
import org.eclipse.syson.diagram.services.DiagramMutationExposeService;
import org.eclipse.syson.diagram.services.DiagramMutationLabelService;
import org.eclipse.syson.diagram.services.DiagramQueryLabelService;
import org.eclipse.syson.diagram.services.aql.DiagramMutationAQLService;
import org.eclipse.syson.diagram.services.aql.DiagramQueryAQLService;
import org.springframework.stereotype.Service;

/**
 * Provides the java services used by the System Data Flow Blank diagram.
 *
 * @author vblainobeo
 */
@Service
public class SDFBViewJavaServiceProvider implements IJavaServiceProvider {
    @Override
    public List<Class<?>> getServiceClasses(View view) {
        if (view.getDescriptions().stream().anyMatch(description -> SDFBViewDiagramDescriptionProvider.DESCRIPTION_NAME.equals(description.getName()))) {
            return List.of(
                    SDFBDiagramService.class,
                    SARepresentationDropServices.class,
                    SDFBDiagramGraphicalDropService.class,
                    CommonCreationService.class,
                    CommonDeletionService.class,
                    CommonQueryService.class,
                    DiagramMutationExposeService.class,
                    DiagramMutationLabelService.class,
                    DiagramMutationAQLService.class,
                    DiagramQueryAQLService.class,
                    DiagramQueryLabelService.class,
                    ViewLabelService.class,
                    ShowRelatedElementsService.class,
                    TransverseRepresentationReconnectToolServices.class,
                    SDFBDiagramCreationService.class,
                    SDFBDiagramSemanticCandidatesService.class,
                    TransverseRepresentationQueryService.class);

        }
        return List.of();
    }
}
