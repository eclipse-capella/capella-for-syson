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

import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramService;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.springframework.stereotype.Service;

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
            return List.of(PABDiagramService.class, PABDiagramSemanticCandidatesService.class, PAMutationService.class, PAQueryService.class);
        }
        return List.of();
    }
}
