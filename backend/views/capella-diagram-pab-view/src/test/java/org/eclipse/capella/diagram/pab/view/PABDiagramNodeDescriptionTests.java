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

import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.tests.diagrams.AbstractDiagramNodeDescriptionTests;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;

/**
 * Checks specific nodes structure on the Physical Architecture Blank diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramNodeDescriptionTests extends AbstractDiagramNodeDescriptionTests {

    @Override
    protected IColorProvider getColorProvider(View view) {
        return new PABViewDescriptionProvider().getColorProvider(view);
    }

    @Override
    protected IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new PABViewDiagramDescriptionProvider();
    }

    @Override
    protected String getFunctionNodeDescriptionName() {
        return FunctionNodeDescriptionProvider.NODE_DESCRIPTION_NAME;
    }

    @Override
    protected String getComponentNodeDescriptionName() {
        return PhysicalComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME;
    }

    @Override
    protected DiagramFamilyEnum getDiagramFamily() {
        return DiagramFamilyEnum.AB;
    }
}
