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

import org.eclipse.capella.common.view.diagram.services.ColorProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.tests.diagrams.AbstractDiagramNodeDescriptionTests;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;

/**
 * Checks that SDFB Function nodes follow the presentation rules for Data Flow Blank diagrams.
 *
 * @author vblainobeo
 */
public class SDFBDiagramNodeDescriptionTests extends AbstractDiagramNodeDescriptionTests {
    @Override
    protected DiagramFamilyEnum getDiagramFamily() {
        return DiagramFamilyEnum.DFB;
    }

    @Override
    protected IColorProvider getColorProvider(View view) {
        return new ColorProvider(view);
    }

    @Override
    protected IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new SDFBViewDiagramDescriptionProvider();
    }

    @Override
    protected String getFunctionNodeDescriptionName() {
        return FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME;
    }

    @Override
    protected String getComponentNodeDescriptionName() {
        return "";
    }
}
