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
package org.eclipse.capella.diagram.oaib.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.eclipse.capella.common.view.diagram.services.ColorProvider;
import org.eclipse.capella.tests.diagrams.AbstractEditableDiagramDescriptionTests;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.sirius.components.view.diagram.GroupPalette;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.junit.jupiter.api.Test;

/**
 * Checks the structure of the Operational Activity Interaction Blank diagram.
 *
 * @author tbezierslafosse
 */
public class OAIBDiagramDescriptionTests extends AbstractEditableDiagramDescriptionTests {

    @Override
    protected IColorProvider getColorProvider(View view) {
        return new ColorProvider(view);
    }

    @Override
    protected IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new OAIBViewDiagramDescriptionProvider();
    }

    @Override
    protected IJavaServiceProvider getJavaServiceProvider() {
        return new OAIBViewJavaServiceProvider();
    }

    @Test
    public void diagramHasANewOperationalProcessToolInTheGroupPalette() {
        assertThat(this.diagramDescription.getGroupPalette()).as("DiagramDescription should have a group palette")
                .isNotNull()
                .extracting(GroupPalette::getNodeTools)
                .asInstanceOf(InstanceOfAssertFactories.list(NodeTool.class))
                .anyMatch(nodeTool -> Objects.equals(nodeTool.getName(), "New Operational Process"));
    }
}
