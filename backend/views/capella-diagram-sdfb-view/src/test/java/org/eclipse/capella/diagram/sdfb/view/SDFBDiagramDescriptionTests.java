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

import static org.assertj.core.api.Assertions.assertThat;

import org.eclipse.capella.tests.diagrams.AbstractEditableDiagramDescriptionTests;
import org.eclipse.sirius.components.view.ChangeContext;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.sirius.components.view.diagram.CreateView;
import org.eclipse.sirius.components.view.diagram.DeleteView;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.diagram.Tool;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.junit.jupiter.api.Test;

/**
 * Checks the structure of the System Data Flux Blank diagram.
 *
 * @author vblainobeo
 */
public class SDFBDiagramDescriptionTests extends AbstractEditableDiagramDescriptionTests {

    @Override
    protected IColorProvider getColorProvider(View view) {
        return new SDFBViewDescriptionProvider().getColorProvider(view);
    }

    @Override
    protected IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new SDFBViewDiagramDescriptionProvider();
    }

    @Override
    protected IJavaServiceProvider getJavaServiceProvider() {
        return new SDFBViewJavaServiceProvider();
    }

    @Test
    public void functionCanBeCreatedOnTheDiagramAndInsideAFunction() {
        assertThat(this.diagramDescription.getNodeDescriptions()).singleElement().satisfies(function -> {
            assertThat(function.getSynchronizationPolicy()).isEqualTo(SynchronizationPolicy.UNSYNCHRONIZED);
            assertThat(function.getReusedChildNodeDescriptions()).containsExactly(function);
            assertThat(this.diagramDescription.getPalette().getNodeTools()).singleElement()
                    .satisfies(tool -> this.assertFunctionCreation(tool, function, "aql:diagram"));
            assertThat(function.getPalette().getNodeTools()).filteredOn(tool -> "New Function".equals(tool.getName())).singleElement()
                    .satisfies(tool -> this.assertFunctionCreation(tool, function, "aql:selectedNode"));
        });
    }

    @Test
    public void functionPaletteProvidesRenameAndBothDeletionActions() {
        var palette = this.diagramDescription.getNodeDescriptions().getFirst().getPalette();
        assertThat(palette.getLabelEditTool().getName()).isEqualTo("Edit");
        assertThat(palette.getLabelEditTool().getBody()).singleElement().isInstanceOfSatisfying(ChangeContext.class,
                edit -> assertThat(edit.getExpression()).isEqualTo("aql:self.directEditNode(newLabel)"));
        assertThat(palette.getDeleteTool().getName()).isEqualTo("Delete from Model");
        assertThat(palette.getDeleteTool().getBody()).singleElement().isInstanceOfSatisfying(ChangeContext.class,
                deletion -> assertThat(deletion.getExpression()).isEqualTo("aql:self.delete()"));
        assertThat(palette.getQuickAccessTools()).singleElement().satisfies(tool -> {
            assertThat(tool.getName()).isEqualTo("Delete from Diagram");
            assertThat(tool.getBody()).singleElement().isInstanceOfSatisfying(DeleteView.class,
                    deletion -> assertThat(deletion.getViewExpression()).isEqualTo("aql:selectedNode"));
        });
    }

    private void assertFunctionCreation(Tool tool, NodeDescription function, String parentViewExpression) {
        assertThat(tool.getName()).isEqualTo("New Function");
        assertThat(tool.getBody()).singleElement().isInstanceOfSatisfying(ChangeContext.class, creation -> {
            assertThat(creation.getExpression()).isEqualTo("aql:self.createFunction()");
            assertThat(creation.getChildren()).singleElement().isInstanceOfSatisfying(CreateView.class, view -> {
                assertThat(view.getElementDescription()).isSameAs(function);
                assertThat(view.getParentViewExpression()).isEqualTo(parentViewExpression);
            });
        });
    }
}
