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

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewDescriptionProvider;
import org.eclipse.sirius.components.view.ColorPalette;
import org.eclipse.sirius.components.view.FixedColor;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.syson.services.ColorProvider;
import org.springframework.stereotype.Service;

/**
 * Registers the Operational Activity Interaction Blank diagram in the application.
 *
 * @author tbezierslafosse
 */
@Service
public class OAIBViewDescriptionProvider implements IDiagramViewDescriptionProvider {

    @Override
    public String getViewDiagramId() {
        return "OperationalActivityInteractionBlank";
    }

    @Override
    public IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new OAIBViewDiagramDescriptionProvider();
    }

    @Override
    public IColorProvider getColorProvider(View view) {
        IColorProvider colorProvider = new ColorProvider(view);
        view.getColorPalettes().add(this.createColorPalette());
        return colorProvider;
    }

    private ColorPalette createColorPalette() {
        var colorPalette = ViewFactory.eINSTANCE.createColorPalette();
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.ACTIVITY_BACKGROUND_COLOR, "#F7DA74"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.ACTIVITY_BORDER_COLOR, "#5B4040"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.ACTIVITY_LABEL_COLOR, "#000000"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.DESCRIBES_BACKGROUND_COLOR, "#72496E"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.INTERACTION_COLOR, "#5B4040"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR, "#F4E9BD"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR_0, "#FF2F1A"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR_1, "#079459"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.OPERATIONAL_PROCESS_BACKGROUND_COLOR_2, "#01C1FF"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.REQUIREMENT_BACKGROUND_COLOR, "#D8C3D6"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.REQUIREMENT_BORDER_COLOR, "#000000"));
        colorPalette.getColors().add(this.createFixedColor(OAIBViewConstants.REQUIREMENT_LABEL_COLOR, "#000000"));
        return colorPalette;
    }

    private FixedColor createFixedColor(String name, String value) {
        var fixedColor = ViewFactory.eINSTANCE.createFixedColor();
        fixedColor.setName(name);
        fixedColor.setValue(value);
        return fixedColor;
    }
}
